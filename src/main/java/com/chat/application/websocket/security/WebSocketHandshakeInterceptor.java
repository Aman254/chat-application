package com.chat.application.websocket.security;

import com.chat.application.common.exception.ApiException;
import com.chat.application.websocket.service.WebSocketTicketService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHandshakeInterceptor
        implements HandshakeInterceptor {

    public static final String PRINCIPAL_ATTRIBUTE =
            "webSocketPrincipal";

    private final WebSocketTicketService ticketService;

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {

        List<String> tickets = UriComponentsBuilder
                .fromUri(request.getURI())
                .build()
                .getQueryParams()
                .get("ticket");

        if (tickets == null || tickets.size() != 1) {

            response.setStatusCode(HttpStatus.UNAUTHORIZED);

            return false;
        }

        try {

            WebSocketTicketData ticketData =
                    ticketService.consume(tickets.getFirst());

            WebSocketPrincipal principal =
                    new WebSocketPrincipal(
                            ticketData.userId(),
                            ticketData.expiresAt()
                    );

            attributes.put(
                    PRINCIPAL_ATTRIBUTE,
                    principal
            );

            return true;

        } catch (ApiException exception) {

            log.debug(
                    "WebSocket authentication rejected: {}",
                    exception.getErrorCode()
            );

            response.setStatusCode(HttpStatus.UNAUTHORIZED);

            return false;

        } catch (RuntimeException exception) {

            log.error(
                    "WebSocket handshake authentication failed.",
                    exception
            );

            response.setStatusCode(
                    HttpStatus.INTERNAL_SERVER_ERROR
            );

            return false;
        }
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception
    ) {
        // No post-handshake processing required.
    }
}