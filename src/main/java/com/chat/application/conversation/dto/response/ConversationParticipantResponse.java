package com.chat.application.conversation.dto.response;

import java.util.UUID;

public record ConversationParticipantResponse(
        UUID id,

        String displayName,

        String avatarUrl
) {
}
