package com.chat.application.message.controller;

import com.chat.application.message.dto.request.SendMessageRequest;
import com.chat.application.message.dto.response.MessageResponse;
import com.chat.application.message.service.MessageService;
import com.chat.application.message.dto.response.MessagePageResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations/{conversationId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID conversationId,
            @Valid @RequestBody SendMessageRequest request
    ) {

        UUID currentUserId =
                UUID.fromString(jwt.getSubject());

        MessageResponse response =
                messageService.sendMessage(
                        currentUserId,
                        conversationId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<MessagePageResponse> getMessages(

            @AuthenticationPrincipal Jwt jwt,

            @PathVariable UUID conversationId,

            @RequestParam(defaultValue = "30")
            int limit,

            @RequestParam(required = false)
            String cursor
    ) {

        UUID currentUserId =
                UUID.fromString(jwt.getSubject());

        MessagePageResponse response =
                messageService.getMessages(
                        currentUserId,
                        conversationId,
                        limit,
                        cursor
                );

        return ResponseEntity.ok(response);
    }
}