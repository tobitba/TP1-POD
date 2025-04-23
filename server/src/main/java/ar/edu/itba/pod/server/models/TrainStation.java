package ar.edu.itba.pod.server.models;

import shared.Shared;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicInteger;

public class TrainStation {

    private final Map<Shared.Size, ConcurrentSkipListSet<Platform>> platforms
            = Collections.synchronizedMap(new EnumMap<>(Shared.Size.class)); //TODO: revisar concurrent

    private final Queue<Shared.TrainMessage> waitingTrains = new ConcurrentLinkedQueue<>();

    private final AtomicInteger platformCount = new AtomicInteger(1);

    public TrainStation() {
        for (Shared.Size size : Shared.Size.values()) {
            platforms.put(size, new ConcurrentSkipListSet<>());
        }
    }

    public int addPlatform(Shared.Size size) {
        if (size == Shared.Size.SIZE_UNSPECIFIED) {
            // error
        }
        platforms.get(size).add(new Platform(platformCount.get(), size));
        return platformCount.getAndAdd(1);
    }

    public Platform getPlatformById(int id) {
        return null;
    }
}
