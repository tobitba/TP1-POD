package ar.edu.itba.pod.server.models;

import shared.Shared;

import java.io.Serializable;

public class Platform implements Comparable<Platform> {

    private final int id;
    private final Shared.Size size;
    private boolean isOpen;
    private shared.Shared.TrainMessage train;

    public Platform(int id, Shared.Size size) {
        Shared.PlatformMessage a;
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

    public Shared.PlatformMessage toMessage() {
        Shared.PlatformMessage pm = Shared.PlatformMessage.newBuilder()
                .setId(id)
                .setTrain(train)
                .build();
        return pm;
    }
}