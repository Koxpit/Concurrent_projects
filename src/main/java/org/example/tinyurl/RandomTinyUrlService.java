package org.example.tinyurl;

public interface RandomTinyUrlService extends TinyUrlService {

    String encode(Long userId, String longUrl, boolean isRandom);
}
