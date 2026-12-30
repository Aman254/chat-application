package com.chat.application.websocket.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.message.dto.request.SendMessageRequest;
import com.chat.application.message.service.MessageService;
import com.chat.application.websocket.dto.request.WebSocketRequest;
import com.chat.application.websocket.dto.request.WebSocketSendMessageRequest;

import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebSocketRequestService {

    private final JsonMapper jsonMapper;

    private final Validator validator;

    private final MessageService messageService;

    public void process(UUID currentUserId, String json) {

        WebSocketRequest request;

        try {

            request = jsonMapper.readValue(
                    json,
                    WebSocketRequest.class
            );

        } catch (RuntimeException exception) {

            throw new ApiException(ErrorCode.BAD_REQUEST);
        }

        if (request == null
                || request.type() == null
                || request.payload() == null
                || !request.payload().isObject()) {

            throw new ApiException(ErrorCode.BAD_REQUEST);
        }

        switch (request.type()) {

            case "SEND_MESSAGE" -> handleSendMessage(currentUserId, request);

            default -> throw new ApiException(ErrorCode.BAD_REQUEST);
        }
    }

    private void handleSendMessage(
            UUID currentUserId,
            WebSocketRequest request
    ) {

        WebSocketSendMessageRequest payload;

        try {

            payload = jsonMapper.treeToValue(
                    request.payload(),
                    WebSocketSendMessageRequest.class
            );

        } catch (RuntimeException exception) {

            throw new ApiException(ErrorCode.BAD_REQUEST);
        }

        if (!validator.validate(payload).isEmpty()) {

            throw new ApiException(ErrorCode.VALIDATION_FAILED);
        }

        messageService.sendMessage(
                currentUserId,
                payload.conversationId(),
                new SendMessageRequest(payload.content())
        );
    }
}