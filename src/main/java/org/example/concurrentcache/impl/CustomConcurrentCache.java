package org.example.concurrentcache.impl;

import org.example.concurrentcache.ConcurrentCache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

public class CustomConcurrentCache implements ConcurrentCache {

    private static final int SEGMENT_COUNT = 64;
    private static final int INITIAL_MAP_CAPACITY = 15625;

    private final ArrayList<HashMap<String, String>> cache = new ArrayList<>(SEGMENT_COUNT);

    public CustomConcurrentCache() {
        for (var i = 0; i < SEGMENT_COUNT; i++) {
            cache.add(i, new HashMap<>(INITIAL_MAP_CAPACITY));
        }
    }

    @Override
    public void set(String key, String value) {
        if (isInvalid(key) || isInvalid(value)) {
            return;
        }
        var segment = getSegment(key);
        synchronized (segment) {
            segment.put(key, value);
        }
    }

    @Override
    public Optional<String> get(String key) {
        if (isInvalid(key)) {
            return Optional.empty();
        }
        var segment = getSegment(key);
        synchronized (segment) {
            return Optional.ofNullable(segment.get(key));
        }
    }

    private HashMap<String, String> getSegment(String key) {
        var index = getIndex(key);
        return cache.get(index);
    }

    private int getIndex(String key) {
        return key.hashCode() & (SEGMENT_COUNT - 1);
    }

    private boolean isInvalid(String input) {
        return input == null || input.isBlank();
    }
}
