package com.chat.application.auth.dto.response;

import com.chat.application.user.enums.Role;

import java.util.UUID;

public record AuthUserResponse(
        UUID id,

        String displayName,

        String email,

        String avatarUrl,

        String bio,

        boolean emailVerified,

        Role role
) {
}
