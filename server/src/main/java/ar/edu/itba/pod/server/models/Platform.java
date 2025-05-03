package ar.edu.itba.pod.server.models;

import ar.edu.itba.pod.server.interfaces.ToMessage;
import shared.PlatformMessage;
import shared.Size;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Platform implements Comparable<Platform>, ToMessage<PlatformMessage> {
    private final int id;
    private final Size size;
    private boolean isOpen;
    private Train train;
    private String announcement = "";
    private boolean shouldBeIgnored = false;
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);

    public Platform(int id, Size size) {
        this.id = id;
        this.size = size;
        isOpen = true;
    }

    @Override
    public int compareTo(Platform other) {
        return Integer.compare(this.id, other.id);
    }

    public int getId(){
        return id;
    }

    public Size getSize() {
        return size;
    }

    public boolean isOpen() {
        boolean isOpen;
        lock.readLock().lock();
        try {
            isOpen = this.isOpen;
        } finally {
            lock.readLock().unlock();
        }
        return isOpen;
    }

    public Train getTrain() {
        Train train;
        lock.readLock().lock();
        try {
            train = this.train;
        } finally {
            lock.readLock().unlock();
        }
        return train;
    }

    public boolean isIdle() {
        return getTrain() == null;
    }

    public boolean shouldBeIgnored() {
        boolean shouldBeIgnored;
        lock.readLock().lock();
        try {
            shouldBeIgnored = this.shouldBeIgnored;
        } finally {
            lock.readLock().unlock();
        }
        return shouldBeIgnored;
    }

    public void setTrain(Train train) {
        lock.writeLock().lock();
        try {
            this.train = train;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void setAnnouncement(String announcement) {
        lock.writeLock().lock();
        try {
            this.announcement = announcement;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void toggle() {
        lock.writeLock().lock();
        try {
            isOpen = !isOpen;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void ignoreFromSearch(boolean ignore) {
        lock.writeLock().lock();
        try {
            shouldBeIgnored = ignore;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public PlatformMessage toMessage() {
        PlatformMessage.Builder builder = PlatformMessage.newBuilder();
        lock.readLock().lock();
        try {
            builder.setId(id)
                    .setSize(size)
                    .setIsOpen(isOpen)
                    .setAnnouncement(announcement);
            if (train != null) {
                builder.setTrain(train.toMessage());
            }
        } finally {
            lock.readLock().unlock();
        }
        return builder.build();
    }
}