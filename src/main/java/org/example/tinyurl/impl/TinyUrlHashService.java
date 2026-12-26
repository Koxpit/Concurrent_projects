package org.example.tinyurl.impl;

import org.example.tinyurl.BaseTinyUrlService;
import org.example.tinyurl.TinyUrlService;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import static org.example.tinyurl.hash.enums.AlgorithmHashTypeEnum.SHA_256;

public class TinyUrlHashService extends BaseTinyUrlService implements TinyUrlService {

    private final ConcurrentHashMap<String, String> hashToLongLinkMap = new ConcurrentHashMap<>();
    private final Object resetLock = new Object();
    private volatile int hashLength = 7;

    @Override
    public String encode(String longUrl) {
        validateUrl(longUrl);
        int retryCount = 0;
        var localHashLength = hashLength;
        var hash = hashService.getHash(SHA_256, longUrl, localHashLength);
        while (true) {
            var existLongUrl = hashToLongLinkMap.putIfAbsent(hash, longUrl);
            if (existLongUrl != null && !Objects.equals(longUrl, existLongUrl)) {
                retryCount = processRetry(retryCount, localHashLength);
                localHashLength = hashLength;
                hash = hashService.getHash(SHA_256, hash, localHashLength);
                continue;
            }
            break;
        }
        return BASE_URL + hash;
    }

    @Override
    public String decode(String tinyUrl) {
        validateUrl(tinyUrl);
        var hash = tinyUrl.substring(tinyUrl.lastIndexOf(URL_SPLIT_SYMBOL) + 1);
        return hashToLongLinkMap.get(hash);
    }

    private int processRetry(int retryCount, int localHashLength) {
        if (++retryCount <= MAX_RETRY_COUNT) {
            return retryCount;
        }
        return resetRetryProcess(localHashLength);
    }

    private int resetRetryProcess(int localHashLength) {
        synchronized (resetLock) {
            if (hashLength >= MAX_HASH_LENGTH) {
                throw new IllegalStateException("Достигнут лимит длины короткой ссылки");
            }
            if (hashLength == localHashLength) {
                ++hashLength;
            }
        }
        return 0;
    }
}
