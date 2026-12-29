package com.chat.application.conversation.controller;

import com.chat.application.conversation.dto.request.CreateDirectConversationRequest;
import com.chat.application.conversation.dto.response.ConversationResponse;
import com.chat.application.conversation.service.ConversationService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping
    public ResponseEntity<ConversationResponse> createConversation(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateDirectConversationRequest request
    ) {

        UUID currentUserId =
                UUID.fromString(jwt.getSubject());

        ConversationResponse response =
                conversationService.createDirectConversation(
                        currentUserId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getConversations(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID currentUserId =
                UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                conversationService.getConversations(currentUserId)
        );
    }
}