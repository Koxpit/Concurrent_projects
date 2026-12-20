package org.example.concurrentcache.impl;

import org.example.concurrentcache.ConcurrentCache;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultConcurrentCache implements ConcurrentCache {

    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    @Override
    public void set(String key, String value) {
        if (isInvalid(key) || isInvalid(value)) {
            return;
        }
        cache.put(key, value);
    }

    @Override
    public Optional<String> get(String key) {
        if (isInvalid(key)) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(key));
    }

    private boolean isInvalid(String input) {
        return input == null || input.isBlank();
    }
}
