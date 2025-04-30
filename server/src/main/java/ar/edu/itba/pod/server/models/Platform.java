package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.PlatformMessage;
import shared.Shared;
import shared.Size;

public class Platform implements Comparable<Platform>, ToMessage<PlatformMessage> {
    private final int id;
    private final Size size;
    private boolean isOpen;
    private Train train;
    private String announcement = "";

    public Platform(int id, Size size) {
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

    public Size getSize() {
        return size;
    }

    public boolean getIsOpen() {
        return isOpen;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public void setAnnouncement(String announcement){
        this.announcement = announcement;
    }

    public String getAnnouncement(){
        return announcement;
    }

    public boolean isIdle() {
        return train == null;
    }

    public void toggle() {
        isOpen = !isOpen;
    }

    @Override
    public PlatformMessage toMessage() {
        PlatformMessage.Builder builder = PlatformMessage.newBuilder();
        builder.setId(id)
                .setSize(size)
                .setIsOpen(isOpen)
                .setAnnouncement(announcement);
        if( train != null){
            builder.setTrain(train.toMessage());
        }
        return builder.build();
    }
}