package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.Shared;

public class Train implements ToMessage<Shared.TrainMessage> {
    String id;
    Shared.Size size;
    int occupancy;
    boolean hasDoubleTraction;
    Platform pendingPlatform = null;

    public Train(String id, Shared.Size size, int occupancy, boolean has_double_traction) {
        this.id = id;
        this.size = size;
        this.occupancy = occupancy;
        this.hasDoubleTraction = has_double_traction;
    }

    @Override
    public Shared.TrainMessage toMessage() {
        return Shared.TrainMessage.newBuilder()
                .setId(id)
                .setSize(size)
                .setOccupancy(occupancy)
                .build();
    }
}