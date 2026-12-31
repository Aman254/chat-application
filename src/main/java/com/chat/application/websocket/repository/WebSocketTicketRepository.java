package com.chat.application.websocket.repository;

import com.chat.application.websocket.security.WebSocketTicketData;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class WebSocketTicketRepository {

    private final StringRedisTemplate redisTemplate;

    public boolean save(
            String tokenHash,
            WebSocketTicketData ticketData,
            Duration ttl
    ) {

        String key = WebSocketTicketRedisKeys.ticket(tokenHash);

        String value = ticketData.userId()
                + "|"
                + ticketData.expiresAt();

        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, value, ttl);

        return Boolean.TRUE.equals(result);
    }

    public Optional<WebSocketTicketData> consume(
            String tokenHash
    ) {

        String key = WebSocketTicketRedisKeys.ticket(tokenHash);

        String value = redisTemplate.opsForValue()
                .getAndDelete(key);

        if (value == null) {
            return Optional.empty();
        }

        String[] parts = value.split("\\|", -1);

        if (parts.length != 2) {
            throw new IllegalStateException(
                    "Invalid WebSocket ticket data."
            );
        }

        UUID userId = UUID.fromString(parts[0]);

        Instant expiresAt = Instant.parse(parts[1]);

        return Optional.of(
                new WebSocketTicketData(
                        userId,
                        expiresAt
                )
        );
    }
}