package org.example.concurrentcache.client;

import org.example.concurrentcache.ConcurrentCache;
import org.example.concurrentcache.impl.CustomConcurrentCache;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

public class ConcurrentCacheClient {

    private final static int REQUEST_BATCH_SIZE = 10000;
    private final ConcurrentCache concurrentCache = new CustomConcurrentCache();

    public void startParallelRequests(int setRequests, int getRequests) {
        int initialWritesToWait = Math.min(setRequests, REQUEST_BATCH_SIZE);
        var startLatch = new CountDownLatch(initialWritesToWait);
        var writeTask = sendSetRequests(setRequests, startLatch);
        var readTask = sendGetRequests(getRequests, startLatch);

        CompletableFuture.allOf(writeTask, readTask).join();
        verifyCacheValues(setRequests);
        IO.println("All cache requests completed");
    }

    private CompletableFuture<Void> sendSetRequests(int requestCount, CountDownLatch startLatch) {
        var executor = Executors.newFixedThreadPool(8);
        return CompletableFuture.runAsync(() -> {
            for (int start = 0; start < requestCount; start += REQUEST_BATCH_SIZE) {
                int end = Math.min(start + REQUEST_BATCH_SIZE, requestCount);
                var batchFutures = new ArrayList<CompletableFuture<Void>>(end - start);

                for (int i = start; i < end; i++) {
                    final int index = i;
                    batchFutures.add(
                            CompletableFuture.runAsync(
                                    () -> {
                                        concurrentCache.set("key" + index, "value" + index);
                                        startLatch.countDown();
                                    }, executor
                            )
                    );
                }
                CompletableFuture.allOf(batchFutures.toArray(new CompletableFuture[0])).join();
            }
        }).whenComplete((res, ex) -> executor.shutdown());
    }

    private CompletableFuture<Void> sendGetRequests(int requestCount, CountDownLatch startLatch) {
        var executor = Executors.newFixedThreadPool(8);
        return CompletableFuture.runAsync(() -> {
            if (!waitUntilFilled(startLatch)) return;
            for (int start = 0; start < requestCount; start += REQUEST_BATCH_SIZE) {
                int end = Math.min(start + REQUEST_BATCH_SIZE, requestCount);
                var batchFutures = new ArrayList<CompletableFuture<Void>>(end - start);
                for (int i = start; i < end; i++) {
                    final int index = i;
                    batchFutures.add(CompletableFuture.runAsync(() -> concurrentCache.get("key" + index), executor));
                }
                CompletableFuture.allOf(batchFutures.toArray(new CompletableFuture[0])).join();
            }
        }).whenComplete((res, ex) -> executor.shutdown());
    }

    private boolean waitUntilFilled(CountDownLatch startLatch) {
        try {
            startLatch.await();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
        return true;
    }

    private void verifyCacheValues(int setRequests) {
        for (int i = 0; i < setRequests; i++) {
            var key = "key" + i;
            var expectedValue = "value" + i;
            var actualValue = concurrentCache.get(key);
            if (actualValue.isEmpty() || !Objects.equals(expectedValue, actualValue.get())) {
                throw new AssertionError(
                        "Data corruption for " + key + ": expected '" + expectedValue + "', but got '" + actualValue + "'"
                );
            }
        }
    }
}
