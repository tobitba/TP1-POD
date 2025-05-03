package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.exceptions.PlatformDoesNotExist;
import shared.PlatformMessage;
import shared.Size;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

public class PlatformCollection implements Iterable<Platform> {
    private final Map<Size, ConcurrentSkipListSet<Platform>> platformsMap = new EnumMap<>(Size.class);
    private final CopyOnWriteArrayList<Platform> platformsList = new CopyOnWriteArrayList<>();
    private final ReentrantLock writePlatformsListLock = new ReentrantLock();

    PlatformCollection() {
        for (shared.Size size : Size.values()) {
            platformsMap.put(size, new ConcurrentSkipListSet<>());
        }
    }

    public int add(Size size) {
        if (size == Size.SIZE_UNSPECIFIED) {
            throw new IllegalArgumentException("Size must be specified");
        }
        Platform platform;
        writePlatformsListLock.lock();
        int id;
        try {
            id = platformsList.size() + 1;
            platform = new Platform(id, size);
            platformsList.add(platform);
        } finally {
            writePlatformsListLock.unlock();
        }
        platformsMap.get(size).add(platform);
        return id;
    }

    public boolean contains(int id) {
        return id > 0 && id <= platformsList.size();
    }

    public Platform getById(int id) {
        if (!contains(id)) {
            throw new PlatformDoesNotExist(id);
        }
        return platformsList.get(id - 1);
    }

    public Platform getFirstAvailableBySize(Size size) {
        ConcurrentSkipListSet<Platform> platformList = platformsMap.get(size);
        for (Platform platform : platformList) {
            if (platform.isOpen() && platform.isIdle() && !platform.shouldBeIgnored()) {
                return platform;
            }
        }
        return null;
    }

    public Platform getAdecuatePlatform(Size size) {
        Platform platform = null;
        switch (size) {
            case SIZE_S:
                platform = getFirstAvailableBySize(Size.SIZE_S);
                if (platform != null) return platform;
            case SIZE_M:
                platform = getFirstAvailableBySize(Size.SIZE_M);
                if (platform != null) return platform;
            case SIZE_L:
                platform = getFirstAvailableBySize(Size.SIZE_L);
                if (platform != null) return platform;
        }
        return null;
    }

    @Override
    public Iterator<Platform> iterator() {
        return platformsList.iterator();
    }

    public List<PlatformMessage> platformMessages() {
        List<PlatformMessage> platformMessages = new ArrayList<>();
        this.forEach(platform -> platformMessages.add(platform.toMessage()));
        return platformMessages;
    }
}
