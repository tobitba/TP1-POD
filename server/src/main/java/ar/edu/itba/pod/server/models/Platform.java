package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.PlatformMessage;
import shared.Size;

public class Platform implements Comparable<Platform>, ToMessage<PlatformMessage> {
    private final int id;
    private final Size size;
    private boolean isOpen;
    private Train train;
    private String announcement = "";
    private boolean shouldBeIgnored = false;

    public Platform(int id, Size size) {
        this.id = id;
        this.size = size;
        isOpen = true;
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

    public boolean isOpen() {
        return isOpen;
    }

    public Train getTrain() {
        return train;
    }

    public String getAnnouncement() {
        return announcement;
    }

    public boolean isIdle() {
        return train == null;
    }

    public boolean shouldBeIgnored() {
        return shouldBeIgnored;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }

    public void toggle() {
        isOpen = !isOpen;
    }

    public void ignoreFromSearch(boolean ignore) {
        shouldBeIgnored = ignore;
    }

    @Override
    public PlatformMessage toMessage() {
        PlatformMessage.Builder builder = PlatformMessage.newBuilder();
        builder.setId(id)
                .setSize(size)
                .setIsOpen(isOpen)
                .setAnnouncement(announcement);
        if (train != null) {
            builder.setTrain(train.toMessage());
        }
        return builder.build();
    }
}