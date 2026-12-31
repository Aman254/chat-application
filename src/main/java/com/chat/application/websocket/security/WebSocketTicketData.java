package com.chat.application.websocket.security;

import java.time.Instant;
import java.util.UUID;

public record WebSocketTicketData(
        UUID userId,
        Instant expiresAt
) {
}