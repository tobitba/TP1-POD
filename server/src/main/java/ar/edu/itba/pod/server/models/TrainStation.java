package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.exceptions.IllegalPlatformToggle;
import ar.edu.itba.pod.server.exceptions.PlatformNotRegistered;
import io.grpc.stub.StreamObserver;
import shared.Size;
import shared.TrainMessage;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

import ar.edu.itba.pod.grpc.alert.PlatformAlert;

public class TrainStation {
    //TODO: revisar concurrent
    private final Map<Size, ConcurrentSkipListSet<Platform>> platforms;
    private final CopyOnWriteArrayList<Platform> orderedPlatforms;
    private final Queue<Train> waitingTrains = new ConcurrentLinkedQueue<>();
    private final BoardManager boardManager;
    private final AlertManager alertManager;
    //TODO: revisar si se puede cambiar por un int comun
    private final AtomicInteger platformCount = new AtomicInteger(0);
    private final ReentrantLock writeOrderedPlatformsLock = new ReentrantLock();
    private final static int PLATFORM_COUNT_INCREMENT = 1;

    public TrainStation(Map<Size, ConcurrentSkipListSet<Platform>> platforms, final CopyOnWriteArrayList<Platform> orderedPlatforms,
                        BoardManager boardManager, AlertManager alertManager) {
        this.platforms = platforms;
        this.orderedPlatforms = orderedPlatforms;
        this.boardManager = boardManager;
        this.alertManager = alertManager;
    }

    public int requestPlatform(TrainMessage request){
        if (isInPlatform(request.getId())){
            return -1; // TODO: throw exception
        }
        // TODO: check history
        int trainCountAhead = getTrainCountAhead(request.getId());
        if (trainCountAhead == -1 && !isInPlatform(request.getId())) {
            Train train = new Train(request.getId(), request.getSize(), request.getOccupancy(), request.getHasDoubleTraction());
            waitingTrains.add(train);
            trainCountAhead = waitingTrains.size() - 1;
        }


        // Si no hay trenes adelante -> asigno plataforma
        // Si hay trenes -> devuelvo trains ahead
        return -1;
    }

    private int getTrainCountAhead(String id){
        int trainCount = 0;
        for (Train train : waitingTrains) {
            if (train.getId().equals(id)) {
                return trainCount;
            }
            trainCount++;
        }
        return -1;
    }

    private Platform assignPlatform(Train train){
        ConcurrentSkipListSet<Platform> platformList = platforms.get(train.getSize());
        for (Platform platform : platformList) {
            if (platform.getIsOpen() && platform.isIdle()){
                return platform;
            }
        }
        return null;
    }

    private boolean isInPlatform(String id){
        for (Platform platform : orderedPlatforms) {
            Train train = platform.getTrain();
            if (train != null && train.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }



    public int addPlatform(Size size) {
        if (size == Size.SIZE_UNSPECIFIED) {
            throw new IllegalArgumentException("Size must be specified");
        }
        int id;
        Platform platform;
        writeOrderedPlatformsLock.lock();
        try {
            id = platformCount.addAndGet(PLATFORM_COUNT_INCREMENT);
            platform = new Platform(id, size);
            orderedPlatforms.add(platform);
        } finally {
            writeOrderedPlatformsLock.unlock();
        }
        platforms.get(size).add(platform);
        return id;
    }

    private boolean containsPlatform(int id){
        return id <= platformCount.get() && id > 0;
    }

    public Platform getPlatformById(int id) {
        if (!containsPlatform(id)) {
            throw new NoSuchElementException("There is no platform with id %d".formatted(id));
        }
        return orderedPlatforms.get(id - 1);
    }

    public Platform togglePlatform(int id) {
        Platform platform = getPlatformById(id);
        synchronized (platform) {
            if (!platform.isIdle()) {
                throw new IllegalPlatformToggle(id);
            }
            platform.toggle();
            alertManager.alertStatus(id, platform.getSize(), platform.getIsOpen());
            return platform;
        }
    }

    public void addPlatformObserver(int id, StreamObserver<PlatformAlert> observer) {
        if (!containsPlatform(id)) {
            throw new NoSuchElementException("There is no platform with id %d".formatted(id));
        }
        alertManager.addObserver(id, observer);
    }

    public void removePlatformObserver(int id) {
        if (!containsPlatform(id)) {
            throw new PlatformNotRegistered(id);
        }
        alertManager.removeObserver(id);
    }
}
