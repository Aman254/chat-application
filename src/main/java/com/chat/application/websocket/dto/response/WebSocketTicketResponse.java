package com.chat.application.websocket.dto.response;

public record WebSocketTicketResponse(
        String ticket,
        long expiresIn
) {
}