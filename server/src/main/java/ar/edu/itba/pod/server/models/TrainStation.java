package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import ar.edu.itba.pod.grpc.train.DepartResponse;
import ar.edu.itba.pod.grpc.train.PlatformRequestMessage;
import ar.edu.itba.pod.server.exceptions.*;
import io.grpc.stub.StreamObserver;
import shared.Size;
import shared.TrainMessage;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;

public class TrainStation {
    //TODO: revisar concurrent
    private final PlatformCollection platforms = new PlatformCollection();
    private final Queue<Train> waitingTrains = new ConcurrentLinkedQueue<>();
    private final BoardManager boardManager;
    private final AlertManager alertManager;
    //TODO: revisar si se puede cambiar por un int común
    private int platformCount = 0;
    private final ReentrantLock writeOrderedPlatformsLock = new ReentrantLock();
    private final static int PLATFORM_COUNT_INCREMENT = 1;
    private final Map<String, Pair<Train, Platform>> trainHistory = new LinkedHashMap<>();
    private final Set<String> trainsOnPlatform = new HashSet<>();

    public TrainStation(BoardManager boardManager, AlertManager alertManager) {
        this.boardManager = boardManager;
        this.alertManager = alertManager;
    }

    public PlatformRequestMessage requestPlatform(TrainMessage request) {
        if (isInPlatform(request.getId())) {
            throw new IllegalArgumentException("Train already in platform.");
        }
        if (trainHistory.containsKey(request.getId())) {
            throw new IllegalArgumentException("Train already left station.");
        }
        PlatformRequestMessage.Builder msgBuilder = PlatformRequestMessage.newBuilder();
        Pair<Integer, Train> trainInQueue = findTrainInQueue(request.getId());
        Train train;
        int trainsAhead;
        if (trainInQueue == null) {
            if (!request.hasSize() || !request.hasOccupancy() || !request.hasHasDoubleTraction()) {
                throw new IllegalArgumentException("Invalid platform request.");
            }
            train = new Train(request.getId(), request.getSize(), request.getOccupancy(), request.getHasDoubleTraction());
            waitingTrains.add(train);
            trainsAhead = waitingTrains.size() - 1;
        } else {
            trainsAhead = trainInQueue.left();
            train = trainInQueue.right();
        }

        msgBuilder.setTrain(train.toMessage()).setQueueSize(trainsAhead);

        if (trainsAhead == 0) {
            Platform platform = platforms.getAdecuatePlatform(train.getSize());
            if (platform == null && train.hasDoubleTraction()) {
                // TODO: acá maybe falta concurrencia xq podría ser que entre que chequeo para platform2
                // se desocupó un andén más grande y podría meter al tren sin splitear.
                Size prevSize = null;
                switch (train.getSize()) {
                    case SIZE_M -> prevSize = Size.SIZE_S;
                    case SIZE_L -> prevSize = Size.SIZE_M;
                }
                Platform platform1 = platforms.getFirstAvailableBySize(prevSize);
                Platform platform2 = platforms.getFirstAvailableBySize(prevSize);
                if (platform1 != null && platform2 != null) {
                    msgBuilder.setPlatform1(platform1.toMessage()).setPlatform2(platform2.toMessage());
                    train.setPendingPlatform1(platform1);
                    train.setPendingPlatform2(platform2);
                    train.split();
                }
            } else if (platform != null) {
                msgBuilder.setPlatform1(platform.toMessage());
                train.setPendingPlatform1(platform);
            }
        }
        return msgBuilder.build();
    }

    private Pair<Integer, Train> findTrainInQueue(String trainId) {
        int trainCount = 0;
        for (Train train : waitingTrains) {
            if (train.getId().equals(trainId)) {
                return new Pair<>(trainCount, train);
            }
            trainCount++;
        }
        return null;
    }

    public Platform assignPlatform(String trainId, int platformId) {
        // getById will throw if platform not found.
        Platform platform = platforms.getById(platformId);
//        System.out.printf("Platform %d\n", platformId);

        Train train = waitingTrains.peek();
        if (train == null) {
            throw new IllegalStateException("No trains in queue.");
        }
//        System.out.printf("Asked for %s found %s\n", trainId, train.getId());
        if (!train.getId().equals(trainId)) {
            throw new IllegalArgumentException("Specified train isn't first in queue.");
        }

        if (train.hasSplit()) {
            if (train.getPendingPlatform1().equals(platform)) {
                if (!platform.isIdle()) {
                    throw new TrainAlreadyInPlatform();
                }
            } else if (train.getPendingPlatform2().equals(platform)) {
                if (!platform.isIdle()) {
                    throw new TrainAlreadyInPlatform();
                }
            } else {
                throw new IncorrectPlatform(platformId, trainId);
            }
        } else {
            if (!train.getPendingPlatform1().equals(platform)) {
                throw new IncorrectPlatform(platformId, trainId);
            }
        }
        if (!platform.isOpen()) throw new PlatformClosed(platformId);

        waitingTrains.remove();
        train.empty();
        platform.setTrain(train);
        trainsOnPlatform.add(train.getId());
        return platform;
    }

    public DepartResponse loadPassengersAndLeave(int platformId, String trainId, int occupancy) {
        Platform platform = platforms.getById(platformId);
        Train train = platform.getTrain();
        if (train == null || !platform.getTrain().getId().equals(trainId)) {
            throw new IllegalArgumentException("Train %s not in platform %d".formatted(trainId, platformId));
        }

        train.loadPassangers(occupancy);

        DepartResponse.Builder resBuilder = DepartResponse.newBuilder().setPlatform(platform.toMessage());

        if (train.hasSplit()) {
            resBuilder.setSplit(!train.isReadyToLeave());
        }

        platform.setTrain(null);
        trainHistory.put(train.getId(), new Pair<>(train, platform));

        return resBuilder.build();
    }

    private boolean isInPlatform(String id) {
        return trainsOnPlatform.contains(id);
    }

    public int addPlatform(Size size) {
        return platforms.add(size);
    }

    public Queue<Train> getWaitingTrains() {
        // TODO: implement lock
        return waitingTrains;
    }

    public Platform getPlatformById(int id) {
        return platforms.getById(id);
    }

    public Platform togglePlatform(int id) {
        Platform platform = getPlatformById(id);
        synchronized (platform) {
            if (!platform.isIdle()) {
                throw new PlatformNotIdle(id);
            }
            platform.toggle();
            alertManager.alertStatus(id, platform.getSize(), platform.isOpen());
            boardManager.update();
            return platform;
        }
    }

    public void addPlatformObserver(int id, StreamObserver<PlatformAlert> observer) {
        if (!platforms.contains(id)) {
            throw new NoSuchElementException("There is no platform with id %d".formatted(id));
        }
        alertManager.addObserver(id, observer);
    }

    public void removePlatformObserver(int id) {
        if (!platforms.contains(id)) {
            throw new PlatformNotRegistered(id);
        }
        alertManager.removeObserver(id);
    }
}
