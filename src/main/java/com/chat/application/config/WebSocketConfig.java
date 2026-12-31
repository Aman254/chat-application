package com.chat.application.config;

import com.chat.application.config.properties.CorsProperties;
import com.chat.application.websocket.handler.ChatWebSocketHandler;
import com.chat.application.websocket.security.WebSocketHandshakeHandler;
import com.chat.application.websocket.security.WebSocketHandshakeInterceptor;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig
        implements WebSocketConfigurer {

    private final ChatWebSocketHandler chatWebSocketHandler;

    private final CorsProperties corsProperties;

    private final WebSocketHandshakeInterceptor
            webSocketHandshakeInterceptor;

    private final WebSocketHandshakeHandler
            webSocketHandshakeHandler;

    @Override
    public void registerWebSocketHandlers(
            WebSocketHandlerRegistry registry
    ) {

        registry.addHandler(
                        chatWebSocketHandler,
                        "/ws/chat"
                )
                .addInterceptors(
                        webSocketHandshakeInterceptor
                )
                .setHandshakeHandler(
                        webSocketHandshakeHandler
                )
                .setAllowedOrigins(
                        corsProperties.allowedOrigins()
                                .toArray(String[]::new)
                );
    }
}