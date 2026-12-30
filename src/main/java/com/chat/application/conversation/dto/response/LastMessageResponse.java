package com.chat.application.conversation.dto.response;

import java.time.Instant;
import java.util.UUID;

public record LastMessageResponse(

        UUID id,

        UUID senderId,

        String content,

        Instant createdAt

) {
}