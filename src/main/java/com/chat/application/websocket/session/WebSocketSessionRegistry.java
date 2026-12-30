package com.chat.application.websocket.session;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class WebSocketSessionRegistry {

    private final ConcurrentMap<
            UUID,
            ConcurrentMap<String, WebSocketSession>
            > sessions = new ConcurrentHashMap<>();

    public void register(
            UUID userId,
            WebSocketSession session
    ) {

        WebSocketSession decoratedSession =
                new ConcurrentWebSocketSessionDecorator(
                        session,
                        5000,
                        64 * 1024
                );

        sessions.compute(userId, (id, userSessions) -> {

            if (userSessions == null) {
                userSessions = new ConcurrentHashMap<>();
            }

            userSessions.put(
                    session.getId(),
                    decoratedSession
            );

            return userSessions;
        });
    }

    public void unregister(
            UUID userId,
            String sessionId
    ) {

        sessions.computeIfPresent(userId, (id, userSessions) -> {

            userSessions.remove(sessionId);

            return userSessions.isEmpty()
                    ? null
                    : userSessions;
        });
    }

    public List<WebSocketSession> getSessions(UUID userId) {

        var userSessions = sessions.get(userId);

        if (userSessions == null) {
            return List.of();
        }

        return List.copyOf(userSessions.values());
    }

    public boolean isOnline(UUID userId) {

        return getSessions(userId)
                .stream()
                .anyMatch(WebSocketSession::isOpen);
    }

    public void sendToSession(
            UUID userId,
            String sessionId,
            TextMessage message
    ) throws IOException {

        var userSessions = sessions.get(userId);

        if (userSessions == null) {
            return;
        }

        WebSocketSession session = userSessions.get(sessionId);

        if (session != null && session.isOpen()) {

            session.sendMessage(message);
        }
    }
}