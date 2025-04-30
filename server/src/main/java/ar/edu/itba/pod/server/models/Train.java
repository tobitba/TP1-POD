package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.Shared;
import shared.Size;
import shared.TrainMessage;

public class Train implements ToMessage<TrainMessage> {
    private String id;
    private Size size;
    private int occupancy;
    private boolean hasDoubleTraction;
    private Platform pendingPlatform = null;

    public Train(String id, Size size, int occupancy, boolean has_double_traction) {
        this.id = id;
        this.size = size;
        this.occupancy = occupancy;
        this.hasDoubleTraction = has_double_traction;
    }

    @Override
    public TrainMessage toMessage() {
        return TrainMessage.newBuilder()
                .setId(id)
                .setSize(size)
                .setOccupancy(occupancy)
                .build();
    }

    public String getId() {
        return id;
    }

    public Size getSize() {
        return size;
    }
}