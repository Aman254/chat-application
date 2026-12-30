package com.chat.application.websocket.handler;

import com.chat.application.common.exception.ApiException;
import com.chat.application.websocket.service.WebSocketRequestService;
import com.chat.application.websocket.session.WebSocketSessionRegistry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionRegistry sessionRegistry;
    private final WebSocketRequestService requestService;

    private final JsonMapper jsonMapper;

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session
    ) throws Exception {

        if (session.getPrincipal() == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        UUID userId = getUserId(session);

        sessionRegistry.register(userId, session);

        log.info(
                "User connected: {}, session: {}, active sessions: {}",
                userId,
                session.getId(),
                sessionRegistry.getSessions(userId).size()
        );
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) throws Exception {

        if (session.getPrincipal() == null) {

            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        UUID currentUserId = getUserId(session);

        try {

            requestService.process(
                    currentUserId,
                    message.getPayload()
            );

        } catch (ApiException exception) {

            sendError(
                    session,
                    currentUserId,
                    exception.getErrorCode().name()
            );

        } catch (RuntimeException exception) {

            log.error(
                    "Failed to process WebSocket request: {}",
                    session.getId(),
                    exception
            );

            sendError(
                    session,
                    currentUserId,
                    "INTERNAL_SERVER_ERROR"
            );
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {

        unregisterSession(session);

        log.info(
                "WebSocket disconnected: {}, status: {}",
                session.getId(),
                status
        );
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception
    ) throws Exception {

        unregisterSession(session);

        log.error(
                "WebSocket transport error: {}",
                session.getId(),
                exception
        );

        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    private UUID getUserId(WebSocketSession session) {

        return UUID.fromString(
                session.getPrincipal().getName()
        );
    }

    private void unregisterSession(WebSocketSession session) {

        if (session.getPrincipal() != null) {

            UUID userId = getUserId(session);

            sessionRegistry.unregister(
                    userId,
                    session.getId()
            );
        }
    }

    private void sendError(
            WebSocketSession session,
            UUID userId,
            String errorCode
    ) throws Exception {

        var payload = Map.of(
                "type", "ERROR",
                "payload", Map.of(
                        "code", errorCode
                )
        );

        String json = jsonMapper.writeValueAsString(payload);

        sessionRegistry.sendToSession(
                userId,
                session.getId(),
                new TextMessage(json)
        );
    }
}