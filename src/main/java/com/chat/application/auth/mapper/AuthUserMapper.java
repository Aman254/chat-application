package com.chat.application.auth.mapper;

import com.chat.application.auth.dto.response.AuthUserResponse;
import com.chat.application.user.entity.User;

public final class AuthUserMapper {
    private AuthUserMapper() {

    }

    public static AuthUserResponse toResponse(User user) {

        return new AuthUserResponse(
                user.getId(),
                user.getDisplay_name(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getBio(),
                user.isEmailVerified(),
                user.getRole()
        );
    }
}