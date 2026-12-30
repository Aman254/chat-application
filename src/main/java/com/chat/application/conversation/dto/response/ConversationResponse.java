package com.chat.application.conversation.dto.response;

import com.chat.application.conversation.enums.ConversationType;

import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(

        UUID id,

        ConversationType type,

        ConversationParticipantResponse participant,

        LastMessageResponse lastMessage,

        Instant createdAt,

        Instant updatedAt

) {
}