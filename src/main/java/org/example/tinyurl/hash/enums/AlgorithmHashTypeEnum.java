package org.example.tinyurl.hash.enums;

public enum AlgorithmHashTypeEnum {

    SHA_256("SHA-256");

    private final String code;

    AlgorithmHashTypeEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
