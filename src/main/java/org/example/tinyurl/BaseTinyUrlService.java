package org.example.tinyurl;

import org.example.tinyurl.hash.HashService;
import org.example.tinyurl.hash.impl.DefaultHashService;

public abstract class BaseTinyUrlService {

    protected static final String BASE_URL = "https://tinyUrl:";
    protected static final int MAX_RETRY_COUNT = 10;
    protected static final String URL_SPLIT_SYMBOL = ":";

    protected final HashService hashService = new DefaultHashService();

    protected void validateUrl(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException();
        }
    }
}
