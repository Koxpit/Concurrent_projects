package org.example.concurrentcache;

import java.util.Optional;

public interface ConcurrentCache {

    void set(String key, String value);

    Optional<String> get(String key);
}
