package com.chat.application.websocket.controller;

import com.chat.application.websocket.dto.response.WebSocketTicketResponse;
import com.chat.application.websocket.service.WebSocketTicketService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class WebSocketTicketController {

    private final WebSocketTicketService webSocketTicketService;

    @PostMapping("/ws-ticket")
    public ResponseEntity<WebSocketTicketResponse> issueTicket(
            @AuthenticationPrincipal Jwt jwt
    ) {

        WebSocketTicketResponse response =
                webSocketTicketService.issue(jwt);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}