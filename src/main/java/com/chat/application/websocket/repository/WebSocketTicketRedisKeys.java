package com.chat.application.websocket.repository;

public final class WebSocketTicketRedisKeys {

    private static final String PREFIX = "chatlify:ws:ticket:";

    private WebSocketTicketRedisKeys() {
    }

    public static String ticket(String tokenHash) {
        return PREFIX + tokenHash;
    }
}