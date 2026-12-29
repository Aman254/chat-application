package com.chat.application.conversation.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateDirectConversationRequest(
        @NotNull(message = "Recipient Id is required")
        UUID recipientId
) {
}
