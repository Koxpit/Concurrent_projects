package org.example.pingpong.enums;

public enum PingPongTypeEnum {
    PING("ping"),
    PONG("pong");

    private final String code;

    PingPongTypeEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
