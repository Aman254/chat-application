package com.chat.application.websocket.security;

import java.security.Principal;
import java.time.Instant;
import java.util.UUID;

public record WebSocketPrincipal(
        UUID userId,
        Instant expiresAt
) implements Principal {

    @Override
    public String getName() {
        return userId.toString();
    }
}