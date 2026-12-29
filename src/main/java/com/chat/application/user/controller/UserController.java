package com.chat.application.user.controller;

import com.chat.application.auth.dto.response.AuthUserResponse;
import com.chat.application.user.dto.response.UserSearchResponse;
import com.chat.application.user.service.UserService;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                userService.getCurrentUser(userId)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserSearchResponse>> searchUsers(
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam
            @NotBlank
            @Email
            @Size(max = 254)
            String email
    ) {

        UUID currentUserId =
                UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                userService.searchByEmail(
                        currentUserId,
                        email
                )
        );
    }
}