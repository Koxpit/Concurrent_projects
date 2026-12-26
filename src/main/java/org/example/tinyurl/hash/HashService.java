package org.example.tinyurl.hash;

import org.example.tinyurl.hash.enums.AlgorithmHashTypeEnum;

public interface HashService {

    String getHash(AlgorithmHashTypeEnum algorithm, String input, int length);
}
