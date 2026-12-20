package org.example.tinyurl;

import org.example.tinyurl.impl.TinyUrlPoolService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

public class TinyUrlPoolServiceTest {

    private static final String LONG_URL = "https://example/serive/api.com";
    private static final String TINY_URL = "https://tinyUrl:%s".formatted("01");

    private final ExecutorService executor = Executors.newFixedThreadPool(1000);

    private TinyUrlPoolService tinyUrlPoolService;

    @BeforeEach
    void setUp() {
        tinyUrlPoolService = new TinyUrlPoolService(5000, 10000);
    }

    @Test
    public void encode() {
        //when
        var tinyUrl = tinyUrlPoolService.encode(LONG_URL);

        //then
        IO.println(tinyUrl);
        assertNotNull(tinyUrl);
        assertEquals(TINY_URL, tinyUrl);
    }

    @Test
    public void encodeCheckDoubleValues() {
        //when
        var tinyUrl1 = tinyUrlPoolService.encode(LONG_URL);
        var tinyUrl2 = tinyUrlPoolService.encode(LONG_URL);

        //then
        assertNotNull(tinyUrl1);
        assertNotNull(tinyUrl2);
        assertEquals(TINY_URL, tinyUrl1);
        assertNotEquals(tinyUrl1, tinyUrl2);
    }

    @Test
    public void decode() {
        //when
        var tinyUrl = tinyUrlPoolService.encode(LONG_URL);
        var longUrl = tinyUrlPoolService.decode(tinyUrl);

        //then
        IO.println(longUrl);
        assertNotNull(longUrl);
        assertEquals(LONG_URL, longUrl);
    }

    @Test
    public void encode_10000_requests_random() {
        //given
        sendEncodeRequests(10000, false);

        //when
        var longUrl = tinyUrlPoolService.decode(TINY_URL);

        //then
        assertNotNull(longUrl);
        assertEquals(LONG_URL, longUrl);
    }

    private void sendEncodeRequests(int requestsCount, boolean isRandomGeneration) {
        var start = LocalTime.now();
        IO.println("Старт отправки запросов: " + start);

        var futureResults = new ArrayList<CompletableFuture<Void>>();
        for (int i = 0; i < requestsCount; i++) {
            final long userId = i;
            futureResults.add(
                    CompletableFuture.runAsync(
                            () -> tinyUrlPoolService.encode(userId, LONG_URL, isRandomGeneration), executor
                    )
            );
        }
        CompletableFuture.allOf(futureResults.toArray(new CompletableFuture[0])).join();
        var finish = LocalTime.now();
        IO.println("Запросы отправились: " + finish);
        IO.println("Время выполнения: " + Duration.between(start, finish).toMillis() + " мс");
    }
}
