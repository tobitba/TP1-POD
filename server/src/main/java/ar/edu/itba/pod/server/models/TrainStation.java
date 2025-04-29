package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.exceptions.IllegalPlatformToggle;
import shared.Size;
import shared.TrainMessage;

import java.util.EnumMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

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

    public Platform getPlatformById(int id) {
        if (id > platformCount.get() || id < 0) {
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
}
