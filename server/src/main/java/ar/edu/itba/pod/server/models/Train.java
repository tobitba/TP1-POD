package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.Size;
import shared.TrainMessage;

import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Train implements ToMessage<TrainMessage> {
    private final String id;
    private final Size size;
    private int occupancy;
    private final boolean doubleTraction;
    private Platform pendingPlatform1 = null;
    private Platform pendingPlatform2 = null;
    private boolean hasSplit = false;
    private boolean half1InPlatform = false;
    private boolean half2InPlatform = false;
    private boolean readyToLeave = true;
    private int unloaded_passengers = 0;
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);

    public Train(String id, Size size, int occupancy, boolean hasDoubleTraction) {
        this.id = id;
        this.size = size;
        this.occupancy = occupancy;
        this.doubleTraction = hasDoubleTraction;
    }

    @Override
    public TrainMessage toMessage() {
        TrainMessage.Builder builder = TrainMessage.newBuilder();
        lock.writeLock().lock();
        try {
            if(unloaded_passengers != 0){
                builder.setUnloaded(unloaded_passengers);
            }
            builder
                    .setId(id)
                    .setSize(size)
                    .setOccupancy(occupancy)
                    .setHasDoubleTraction(doubleTraction)
                    .build();
        } finally {
            lock.writeLock().unlock();
        }
        return builder.build();
    }

    public String getId() {
        return id;
    }

    public Size getSize() {
        return size;
    }

    public boolean hasDoubleTraction() {
        return doubleTraction;
    }

    public Platform getPendingPlatform1() {
        return pendingPlatform1;
    }

    public Platform getPendingPlatform2() {
        return pendingPlatform2;
    }

    public boolean hasSplit() {
        return this.hasSplit;
    }

    public boolean hasExactlyOneHalfInPlatform() {
        return half1InPlatform ^ half2InPlatform;
    }

    public boolean hasBothHalvesInPlatform() {
        return half1InPlatform && half2InPlatform;
    }

    public boolean isReadyToLeave() {
        return readyToLeave;
    }

    public void unload() {
        lock.writeLock().lock();
        try {
            this.unloaded_passengers = this.occupancy;
            this.occupancy = 0;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void loadPassengers(int passengerCount) {
        lock.writeLock().lock();
        try {
            this.occupancy += passengerCount;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void setPendingPlatform1(Platform pendingPlatform) {
        pendingPlatform1 = pendingPlatform;
    }

    public void setPendingPlatform2(Platform pendingPlatform) {
        pendingPlatform2 = pendingPlatform;
    }

    public void split() {
        if (!doubleTraction) throw new IllegalStateException("Failed to split - Train isn't double-traction.");
        this.hasSplit = true;
        this.readyToLeave = false;
    }

    public void setHalf1InPlatform(boolean half1InPlatform) {
        this.half1InPlatform = half1InPlatform;
    }

    public void setHalf2InPlatform(boolean half2InPlatform) {
        this.half2InPlatform = half2InPlatform;
    }

    public void setReadyToLeave() {
        this.readyToLeave = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Train train)) return false;
        // Objects.equals() is null-safe.
        return Objects.equals(id, train.id);
    }

    @Override
    public int hashCode() {
        // Objects.hashCode() is null-safe.
        return Objects.hashCode(id);
    }
}