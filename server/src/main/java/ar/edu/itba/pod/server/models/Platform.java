package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.Shared;

public class Platform implements Comparable<Platform>, ToMessage<Shared.PlatformMessage> {

    private final int id;
    private final Shared.Size size;
    private boolean isOpen;
    private Train train;

    public Platform(int id, Shared.Size size) {
        this.id = id;
        this.size = size;
        isOpen = true; // Asumo que se crea abierto y libre.
    }

    @Override
    public int compareTo(Platform other) {
        return Integer.compare(this.id, other.id);
    }

    public int getId() {
        return id;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public boolean isIdle() {
        return train == null;
    }

    public void toggle() {
        isOpen = !isOpen;
    }

    @Override
    public Shared.PlatformMessage toMessage() {
        return Shared.PlatformMessage.newBuilder()
                .setId(id)
                .setSize(size)
                .setIsOpen(isOpen)
                .setTrain(train.toMessage())
                .build();
    }
}