package ar.edu.itba.pod.server.models;

import java.util.HashSet;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ConcurrentHashSet<T> extends HashSet<T> {
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);

    @Override
    public boolean contains(Object o) {
        boolean contains;
        lock.readLock().lock();
        try{
            contains = super.contains(o);
        } finally {
            lock.readLock().unlock();
        }
        return contains;
    }

    @Override
    public boolean add(T t) {
        boolean added;
        lock.writeLock().lock();
        try {
            added = super.add(t);
        } finally {
            lock.writeLock().unlock();
        }
        return added;
    }

    @Override
    public boolean remove(Object o) {
        boolean added;
        lock.writeLock().lock();
        try {
            added = super.remove(o);
        } finally {
            lock.writeLock().unlock();
        }
        return added;
    }
}
