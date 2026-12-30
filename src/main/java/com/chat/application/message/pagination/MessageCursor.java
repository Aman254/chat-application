package com.chat.application.message.pagination;

import java.time.Instant;
import java.util.UUID;

public record MessageCursor(

        Instant createdAt,

        UUID messageId

) {
}