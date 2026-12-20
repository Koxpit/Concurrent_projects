package org.example.concurrentcache.client;

import org.example.concurrentcache.ConcurrentCache;
import org.example.concurrentcache.impl.CustomConcurrentCache;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConcurrentCacheClient {

    private final ExecutorService writerExecutor = Executors.newFixedThreadPool(8);
    private final ExecutorService readerExecutor = Executors.newFixedThreadPool(8);
    private final ConcurrentCache concurrentCache = new CustomConcurrentCache();

    public void startParallelRequests(int setRequests, int getRequests) {
        var writeTask = sendSetRequests(setRequests);

        try {
            Thread.sleep(10);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }

        var readTask = sendGetRequests(getRequests);

        CompletableFuture.allOf(writeTask, readTask).join();
        concurrentCache.get("key" + 0);
        IO.println("All requests completed");
    }

    private CompletableFuture<Void> sendSetRequests(int requestCount) {
        var futures = new ArrayList<CompletableFuture<Void>>();
        for (var i = 0; i < requestCount; i++) {
            final int index = i;
            futures.add(CompletableFuture.runAsync(() -> concurrentCache.set("key" + index, "value" + index), writerExecutor));
        }
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    private CompletableFuture<Void> sendGetRequests(int requestCount) {
        var futures = new ArrayList<CompletableFuture<Void>>();
        for (var i = 0; i < requestCount; i++) {
            final int index = i;
            futures.add(CompletableFuture.runAsync(() -> concurrentCache.get("key" + index), readerExecutor));
        }
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }
}
