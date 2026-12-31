package com.chat.application.websocket.security;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

@Component
public class WebSocketHandshakeHandler
        extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(
            ServerHttpRequest request,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {

        Object principal = attributes.get(
                WebSocketHandshakeInterceptor.PRINCIPAL_ATTRIBUTE
        );

        if (principal instanceof WebSocketPrincipal webSocketPrincipal) {

            return webSocketPrincipal;
        }

        throw new IllegalStateException(
                "Authenticated WebSocket principal is missing."
        );
    }
}