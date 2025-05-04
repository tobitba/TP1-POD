package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.grpc.alert.PlatformAlert;
import ar.edu.itba.pod.grpc.board.Board;
import ar.edu.itba.pod.grpc.train.DepartResponse;
import ar.edu.itba.pod.grpc.train.PlatformRequestMessage;
import ar.edu.itba.pod.grpc.train.ProceedResponse;
import ar.edu.itba.pod.server.exceptions.*;
import io.grpc.stub.StreamObserver;
import shared.Size;
import shared.TrainMessage;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class TrainStation {
    //TODO: revisar concurrent
    private final PlatformCollection platforms = new PlatformCollection();
    private final Queue<Train> waitingTrains = new ConcurrentLinkedQueue<>();
    private final Lock waitingTrainLock = new ReentrantLock();
    private int trainCount = 0;
    private final BoardManager boardManager;
    private final AlertManager alertManager;
    private final Map<String, Pair<Train, Platform>> trainHistory = new ConcurrentLinkedHashMap<>();
    private final Set<String> trainsOnPlatform = new ConcurrentHashSet<>();
    private final Lock requestPlatformLock = new ReentrantLock();

    public TrainStation(BoardManager boardManager, AlertManager alertManager) {
        this.boardManager = boardManager;
        this.alertManager = alertManager;
    }

    public PlatformRequestMessage requestPlatform(TrainMessage request) {
        if (trainsOnPlatform.contains(request.getId())) {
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
                throw new IllegalArgumentException("Arguments missing from platform request.");
            }
            train = new Train(request.getId(), request.getSize(), request.getOccupancy(), request.getHasDoubleTraction());
            waitingTrainLock.lock();
            try {
                trainsAhead = trainCount++;
                waitingTrains.add(train);
            } finally {
                waitingTrainLock.unlock();
            }
        } else {
            trainsAhead = trainInQueue.left();
            train = trainInQueue.right();
        }

        msgBuilder.setTrain(train.toMessage()).setQueueSize(trainsAhead);

        if (trainsAhead == 0) {
            synchronized (train) {
                if (trainsOnPlatform.contains(request.getId())) {
                    throw new IllegalArgumentException("Train already in platform.");
                }
                if (trainHistory.containsKey(request.getId())) {
                    throw new IllegalArgumentException("Train already left station.");
                }
                if (train.hasSplit() && train.hasExactlyOneHalfInPlatform()) {
                    msgBuilder
                            .setPlatform1(train.getPendingPlatform1().toMessage())
                            .setPlatform2(train.getPendingPlatform2().toMessage());
                } else {
                    Platform platform = platforms.getAdecuatePlatform(train.getSize());
                    if (platform == null && train.hasDoubleTraction() && train.getSize() != Size.SIZE_S) {
                        // TODO: acá maybe falta concurrencia xq podría ser que entre que chequeo para platform2
                        // se desocupó un andén más grande y podría meter al tren sin splitear.
                        Size prevSize = null;
                        switch (train.getSize()) {
                            case SIZE_M -> prevSize = Size.SIZE_S;
                            case SIZE_L -> prevSize = Size.SIZE_M;
                        }
                        requestPlatformLock.lock();
                        try {
                            Platform platform1 = platforms.getFirstAvailableBySize(prevSize);
                            if (platform1 != null) {
                                platform1.ignoreFromSearch(true);
                                Platform platform2 = platforms.getFirstAvailableBySize(prevSize);
                                platform1.ignoreFromSearch(false);
                                if (platform2 != null) {
                                    msgBuilder.setPlatform1(platform1.toMessage()).setPlatform2(platform2.toMessage());
                                    train.setPendingPlatform1(platform1);
                                    train.setPendingPlatform2(platform2);
                                    train.split();
                                    alertManager.alertProceed(platform1.getId(), platform1.getSize(), train.toMessage());
                                    alertManager.alertProceed(platform2.getId(), platform2.getSize(), train.toMessage());
                                }
                            }
                        } finally {
                            requestPlatformLock.unlock();
                        }
                    } else if (platform != null) {
                        msgBuilder.setPlatform1(platform.toMessage());
                        train.setPendingPlatform1(platform);
                        alertManager.alertProceed(platform.getId(), platform.getSize(), train.toMessage());
                    }
                }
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

    public ProceedResponse proceedToPlatform(String trainId, int platformId) {
        // getById will throw if platform not found.
        Platform platform = platforms.getById(platformId);

        Train train = waitingTrains.peek();
        if (train == null) {
            throw new IllegalStateException("No trains in queue.");
        }
        if (!train.getId().equals(trainId)) {
            throw new IllegalArgumentException("Specified train isn't first in queue.");
        }

        boolean half1InPlatform = false;
        boolean half2InPlatform = false;

        TrainMessage trainMessage = train.toMessage();
        ProceedResponse.Builder res = ProceedResponse.newBuilder();

        synchronized (train) {
            if (train.hasSplit()) {
                if (train.getPendingPlatform1().equals(platform)) {
                    if (!platform.isIdle()) {
                        throw new TrainAlreadyInPlatform();
                    }
                    half1InPlatform = true;
                } else if (train.getPendingPlatform2().equals(platform)) {
                    if (!platform.isIdle()) {
                        throw new TrainAlreadyInPlatform();
                    }
                    half2InPlatform = true;
                } else {
                    throw new IncorrectPlatform(platformId, trainId);
                }
            } else {
                if (!train.getPendingPlatform1().equals(platform)) {
                    throw new IncorrectPlatform(platformId, trainId);
                }
            }
            synchronized (platform) {
                if (!platform.isOpen()) throw new PlatformClosed(platformId);
                // Need to check for isIdle in case assignPlatform is called twice at the
                // same time for the first train in queue.
                if (!platform.isIdle()) throw new TrainAlreadyInPlatform();
                platform.setTrain(train);
                if (half1InPlatform) train.setHalf1InPlatform(true);
                else if (half2InPlatform) train.setHalf2InPlatform(true);
            }
            // Need to create message before unloading or the response will say that 0
            // passengers where unloaded...
            res.setPlatform(platform.toMessage());
            if (!train.hasSplit() || train.hasBothHalvesInPlatform()) {
                train.unload();
                trainsOnPlatform.add(train.getId());
                waitingTrainLock.lock();
                try {
                    waitingTrains.remove();
                    --trainCount;
                } finally {
                    waitingTrainLock.unlock();
                }
            } else {
                // This is the case that the train has split and only one half is in platform.
                res.setIsFirstHalf(true);
            }
        }

        boardUpdate();
        alertManager.alertUnload(platformId, platform.getSize(), trainMessage);
        return res.build();
    }

    public DepartResponse loadPassengersAndLeave(int platformId, String trainId, int occupancy) {
        Platform platform = platforms.getById(platformId);
        Train train = platform.getTrain();
        if (train == null) {
            throw new IllegalArgumentException("Train %s not in platform %d".formatted(trainId, platformId));
        }

        DepartResponse.Builder resBuilder = DepartResponse.newBuilder();
        synchronized (train) {
            // Checking for `platform.getTrain() == null` again is necessary in case we get two
            // depart requests for same train.
            if (platform.getTrain() == null || !platform.getTrain().getId().equals(trainId)) {
                throw new IllegalArgumentException("Train %s not in platform %d".formatted(trainId, platformId));
            }

            train.loadPassengers(occupancy);

            boolean isReadyToLeave = false;
            if (train.hasSplit()) {
                if (!train.isReadyToLeave()) {
                    resBuilder.setIsReadyToLeave(true);
                    train.setReadyToLeave();
                } else {
                    resBuilder.setIsReadyToLeave(false);
                    isReadyToLeave = true;
                }
            }

            resBuilder.setPlatform(platform.toMessage());
            platform.setTrain(null);

            // Order of operations in important in case 2.1 is called for train A
            // at the same time 2.3 is called for train A.
            if (!train.hasSplit() || isReadyToLeave) {
                trainHistory.put(train.getId(), new Pair<>(train, platform));
                trainsOnPlatform.remove(train.getId());
            }
        }

        boardUpdate();
        alertManager.alertLoad(platformId, platform.getSize(), train.toMessage());
        return resBuilder.build();
    }

    public int addPlatform(Size size) {
        int id = platforms.add(size);
        boardUpdate();
        return id;
    }

    public Queue<Train> getWaitingTrains() {
        return waitingTrains;
    }

    public Collection<Pair<Train, Platform>> getTrainHistory() {
        return trainHistory.values();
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
            boardUpdate();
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

    public void setBoardAnnouncement(int platformId, String announcement) {
        Platform platform = platforms.getById(platformId);
        platform.setAnnouncement(announcement);
        alertManager.alertNewMessage(platformId, platform.getSize(), announcement);
        boardManager.update(platforms.platformMessages());
    }

    public Board getBoard() {
        return boardManager.getBoard(platforms.platformMessages());
    }

    public void boardUpdate() {
        boardManager.update(platforms.platformMessages());
    }

    public void addBoardObserver(StreamObserver<Board> observer) {
        boardManager.addObserver(observer);
    }

    public void removeBoardObserver(StreamObserver<Board> observer) {
        boardManager.removeObserver(observer);
    }
}
