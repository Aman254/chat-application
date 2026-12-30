package com.chat.application.websocket.dto.request;

import tools.jackson.databind.JsonNode;

public record WebSocketRequest(

        String type,

        JsonNode payload

) {
}