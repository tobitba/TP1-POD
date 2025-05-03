package ar.edu.itba.pod.server.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ConcurrentLinkedHashMap<K, V> extends LinkedHashMap<K, V> {
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);

    @Override
    public V put(K key, V value) {
        V previous;
        lock.writeLock().lock();
        try {
            previous = super.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
        return previous;
    }

    @Override
    public boolean containsKey(Object key) {
        boolean contains;
        lock.readLock().lock();
        try {
            contains = super.containsKey(key);
        } finally {
            lock.readLock().unlock();
        }
        return contains;
    }

    @Override
    public Collection<V> values() {
        Collection<V> values;
        lock.readLock().lock();
        try {
            values = new ArrayList<>(super.values());
        } finally {
            lock.readLock().unlock();
        }
        return values;
    }
}
