package com.chat.application.websocket.service;

import com.chat.application.websocket.session.WebSocketSessionRegistry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketMessageService {

    private final WebSocketSessionRegistry sessionRegistry;

    private final JsonMapper jsonMapper;

    public void sendToUser(UUID userId, Object payload) {

        String json = jsonMapper.writeValueAsString(payload);

        TextMessage message = new TextMessage(json);

        for (WebSocketSession session :
                sessionRegistry.getSessions(userId)) {

            if (!session.isOpen()) {

                sessionRegistry.unregister(
                        userId,
                        session.getId()
                );

                continue;
            }

            try {

                session.sendMessage(message);

            } catch (IOException | RuntimeException exception) {

                log.warn(
                        "Failed to deliver message to session: {}",
                        session.getId(),
                        exception
                );

                sessionRegistry.unregister(
                        userId,
                        session.getId()
                );

                closeSession(session);
            }
        }
    }

    private void closeSession(WebSocketSession session) {

        try {

            if (session.isOpen()) {
                session.close(CloseStatus.SERVER_ERROR);
            }

        } catch (IOException | RuntimeException exception) {

            log.debug(
                    "Failed to close session: {}",
                    session.getId(),
                    exception
            );
        }
    }
}