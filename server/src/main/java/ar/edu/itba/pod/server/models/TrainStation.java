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
import java.util.concurrent.atomic.AtomicInteger;

public class TrainStation {
    //TODO: revisar concurrent
    private final Map<Size, ConcurrentSkipListSet<Platform>> platforms;
    private final Queue<TrainMessage> waitingTrains = new ConcurrentLinkedQueue<>();
    private final BoardManager boardManager;
    private final AtomicInteger platformCount = new AtomicInteger(0);
    private final static int PLATFORM_COUNT_INCREMENT = 1;

    public TrainStation(Map<Size, ConcurrentSkipListSet<Platform>> platforms, BoardManager boardManager) {
        this.platforms = platforms;
        this.boardManager = boardManager;
    }

    public int addPlatform(Size size) {
        if (size == Size.SIZE_UNSPECIFIED) {
            throw new IllegalArgumentException("Size must be specified");
        }
        int id = platformCount.addAndGet(PLATFORM_COUNT_INCREMENT);
        platforms.get(size).add(new Platform(id, size));
        return id;
    }

    public Platform getPlatformById(int id) {
        if (id > platformCount.get()) {
            throw new NoSuchElementException("There is no platform with id %d".formatted(id));
        }
        for (ConcurrentSkipListSet<Platform> sizePlatforms : platforms.values()) {
            for (Platform platform : sizePlatforms) {
                if (platform.getId() == id) {
                    return platform;
                }
            }
        }
        throw new RuntimeException("This should never happen");
    }

    public Platform togglePlatform(int id) {
        Platform platform = getPlatformById(id);
        synchronized (platform) {
            if (!platform.isIdle()) {
                throw new IllegalPlatformToggle(id);
            }
            platform.toggle();
            return platform;
        }
    }
}
