package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.Size;
import shared.TrainMessage;

import java.util.Objects;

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

    public Train(String id, Size size, int occupancy, boolean hasDoubleTraction) {
        this.id = id;
        this.size = size;
        this.occupancy = occupancy;
        this.doubleTraction = hasDoubleTraction;
    }

    @Override
    public TrainMessage toMessage() {
        return TrainMessage.newBuilder()
                .setId(id)
                .setSize(size)
                .setOccupancy(occupancy)
                .setHasDoubleTraction(doubleTraction)
                .build();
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

    public int getOccupancy() {
        return occupancy;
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

//    public boolean hasHalf1InPlatform() {
//        return half1InPlatform;
//    }
//
//    public boolean hasHalf2InPlatform() {
//        return half2InPlatform;
//    }

    public boolean hasExactlyOneHalfInPlatform() {
        return half1InPlatform ^ half2InPlatform;
    }

    public boolean hasBothHalvesInPlatform() {
        return half1InPlatform && half2InPlatform;
    }

    public boolean isReadyToLeave() {
        return this.readyToLeave;
    }

    public void unload() {
        this.occupancy = 0;
    }

    public void loadPassangers(int passengerCount) {
        this.occupancy += passengerCount;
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

    public void setHalf1InPlatform() {
        half1InPlatform = true;
    }

    public void setHalf2InPlatform() {
        half2InPlatform = true;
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