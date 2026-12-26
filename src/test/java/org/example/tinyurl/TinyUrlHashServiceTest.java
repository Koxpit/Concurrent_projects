package org.example.tinyurl;

import org.example.tinyurl.impl.TinyUrlHashService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TinyUrlHashServiceTest {

    private static final String LONG_URL = "https://example/serive/api.com";
    private static final String TINY_URL = "https://tinyUrl:%s".formatted("3f55c41");

    private TinyUrlHashService tinyUrlHashService;

    @BeforeEach
    void setUp() {
        tinyUrlHashService = new TinyUrlHashService();
    }

    @Test
    public void encode() {
        //when
        var tinyUrl = tinyUrlHashService.encode(LONG_URL);

        //then
        IO.println(tinyUrl);
        assertNotNull(tinyUrl);
        assertEquals(TINY_URL, tinyUrl);
    }

    @Test
    public void encodeCheckDoubleValues() {
        //when
        var tinyUrl1 = tinyUrlHashService.encode(LONG_URL);
        var tinyUrl2 = tinyUrlHashService.encode(LONG_URL);

        //then
        assertNotNull(tinyUrl1);
        assertNotNull(tinyUrl2);
        assertEquals(TINY_URL, tinyUrl1);
        assertEquals(tinyUrl1, tinyUrl2);
    }

    @Test
    public void decode() {
        //when
        var tinyUrl = tinyUrlHashService.encode(LONG_URL);
        var longUrl = tinyUrlHashService.decode(tinyUrl);

        //then
        IO.println(longUrl);
        assertNotNull(longUrl);
        assertEquals(LONG_URL, longUrl);
    }
}
