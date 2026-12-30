package com.chat.application.message.event;

import com.chat.application.message.dto.response.MessageResponse;

import java.util.List;
import java.util.UUID;

public record MessageCreatedEvent(

        MessageResponse message,

        List<UUID> participantIds

) {

    public MessageCreatedEvent {
        participantIds = List.copyOf(participantIds);
    }
}