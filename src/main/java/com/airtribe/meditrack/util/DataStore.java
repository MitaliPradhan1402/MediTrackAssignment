package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic in-memory store keyed by entity ID.
 * Backed by a HashMap for O(1) lookup and an ArrayList to keep insertion order.
 * Methods are synchronized for basic thread safety.
 *
 * @param <T> any MedicalEntity subtype
 */
public class DataStore<T extends MedicalEntity> implements Iterable<T> {

    private final Map<Integer, T> index = new HashMap<>();
    private final List<T> items = new ArrayList<>();

    public synchronized void save(T item) {
        T old = index.put(item.getId(), item);
        if (old != null) {
            items.remove(old);
        }
        items.add(item);
    }

    public synchronized Optional<T> findById(int id) {
        return Optional.ofNullable(index.get(id));
    }

    public synchronized boolean delete(int id) {
        T removed = index.remove(id);
        if (removed != null) {
            items.remove(removed);
            return true;
        }
        return false;
    }

    public synchronized List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public synchronized List<T> findAll(Predicate<T> filter) {
        return items.stream().filter(filter).collect(Collectors.toList());
    }

    public synchronized List<T> findAllSorted(Comparator<T> comparator) {
        List<T> copy = new ArrayList<>(items);
        copy.sort(comparator);
        return copy;
    }

    public synchronized int size() {
        return items.size();
    }

    public synchronized void clear() {
        items.clear();
        index.clear();
    }

    /** Iterator over a snapshot (safe against concurrent modification). */
    @Override
    public Iterator<T> iterator() {
        return findAll().iterator();
    }
}
