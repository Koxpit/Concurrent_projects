package org.example.tinyurl;

public interface TinyUrlService {

    String encode(String longUrl);

    String decode(String tinyUrl);
}
