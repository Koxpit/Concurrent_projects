package org.example.tinyurl.impl;

import org.example.tinyurl.BaseTinyUrlService;
import org.example.tinyurl.RandomTinyUrlService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

public class TinyUrlPoolService extends BaseTinyUrlService implements RandomTinyUrlService {

    private final static int NETWORK_WAITING_MS = 200;
    private final int ALLOCATE_POOL_SIZE;
    private final int MAX_POOL_SIZE;
    private final ConcurrentHashMap<String, String> tinyToLongLinkMap = new ConcurrentHashMap<>();
    private final Object resetLock = new Object();
    private final Map<String, AtomicLong> userRequestCounters = new ConcurrentHashMap<>();
    private final Queue<String> randomTinyLinkPool = new ConcurrentLinkedQueue<>();
    private final Random random = new Random();

    public TinyUrlPoolService(int allocationPoolSize, int maxPoolSize) {
        this.ALLOCATE_POOL_SIZE = allocationPoolSize;
        this.MAX_POOL_SIZE = maxPoolSize;
        for (int i = 0; i < ALLOCATE_POOL_SIZE; i++) {
            randomTinyLinkPool.add(BASE_URL + random.nextInt(0, Integer.MAX_VALUE));
        }
    }

    @Override
    public String encode(Long userId, String longUrl, boolean isRandom) {
        startNetworkWaiting();

        if (!isRandom) {
            var userRequestCounter = userRequestCounters.computeIfAbsent(
                    userId.toString(), id -> new AtomicLong(0L)
            );
            var userRequestCounts = userRequestCounter.incrementAndGet();
            var tinyUrl = BASE_URL + userId + userRequestCounts;
            tinyToLongLinkMap.put(tinyUrl, longUrl);
            return tinyUrl;
        }

        var tinyUrl = randomTinyLinkPool.poll();
        if (tinyUrl == null || tinyToLongLinkMap.size() > MAX_POOL_SIZE) {
            synchronized (resetLock) {
                tinyUrl = randomTinyLinkPool.poll();
                if (tinyUrl == null) {
                    for (int i = 0; i < ALLOCATE_POOL_SIZE; i++) {
                        randomTinyLinkPool.add(BASE_URL + random.nextInt(0, Integer.MAX_VALUE));
                    }
                    tinyUrl = randomTinyLinkPool.poll();
                }
                if (tinyToLongLinkMap.size() > MAX_POOL_SIZE) {
                    var tinyLinks = tinyToLongLinkMap.keys();
                    var requiredSize = tinyToLongLinkMap.size() - ALLOCATE_POOL_SIZE;
                    while (tinyLinks.hasMoreElements() && tinyToLongLinkMap.size() != requiredSize) {
                        tinyToLongLinkMap.remove(tinyLinks.nextElement());
                    }
                }
            }
        }
        tinyToLongLinkMap.put(tinyUrl, longUrl);
        return tinyUrl;
    }

    @Override
    public String encode(String longUrl) {
        return encode(Long.parseLong(String.valueOf(ThreadLocalRandom.current().nextInt())), longUrl, true);
    }

    @Override
    public String decode(String tinyUrl) {
        validateUrl(tinyUrl);
        return tinyToLongLinkMap.get(tinyUrl);
    }

    private void startNetworkWaiting() {
        try {
            Thread.sleep(NETWORK_WAITING_MS);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }
}
