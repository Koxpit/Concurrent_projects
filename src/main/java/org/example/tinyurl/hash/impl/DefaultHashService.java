package org.example.tinyurl.hash.impl;

import org.example.tinyurl.hash.HashService;
import org.example.tinyurl.hash.enums.AlgorithmHashTypeEnum;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class DefaultHashService implements HashService {

    @Override
    public String getHash(AlgorithmHashTypeEnum algorithm, String input, int length) {
        try {
            var digest = MessageDigest.getInstance(algorithm.toString());
            var hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes).substring(0, length);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
