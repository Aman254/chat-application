package com.chat.application.user.dto.response;

import java.util.UUID;

public record UserSearchResponse(
        UUID id,
        String displayName,
        String avatarUrl,
        String bio
) {
}
