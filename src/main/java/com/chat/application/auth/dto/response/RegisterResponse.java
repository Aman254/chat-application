package com.chat.application.auth.dto.response;

import java.util.UUID;

public record RegisterResponse(

        String message,

        UUID userId,

        String displayName,

        String email,

        boolean emailVerified

) {
}