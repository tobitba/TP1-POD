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
    private final Queue<TrainMessage> waitingTrains = new ConcurrentLinkedQueue<>();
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

    public Queue<TrainMessage> getWaitingTrains() {
        // TODO: implement lock
        return waitingTrains;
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
            boardManager.update();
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
