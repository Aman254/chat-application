package com.chat.application.message.pagination;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.Base64;
import java.util.UUID;

@Component
public class MessageCursorCodec {

    private static final int MAX_CURSOR_LENGTH = 256;

    public String encode(MessageCursor cursor) {

        String value =
                cursor.createdAt().toString()
                        + "|"
                        + cursor.messageId().toString();

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        value.getBytes(StandardCharsets.UTF_8)
                );
    }

    public MessageCursor decode(String cursor) {

        if (cursor == null
                || cursor.isBlank()
                || cursor.length() > MAX_CURSOR_LENGTH) {

            throw new ApiException(
                    ErrorCode.INVALID_CURSOR
            );
        }

        try {

            byte[] decodedBytes =
                    Base64.getUrlDecoder().decode(cursor);

            String decodedValue = new String(
                    decodedBytes,
                    StandardCharsets.UTF_8
            );

            String[] parts =
                    decodedValue.split("\\|", -1);

            if (parts.length != 2) {

                throw new ApiException(
                        ErrorCode.INVALID_CURSOR
                );
            }

            Instant createdAt =
                    Instant.parse(parts[0]);

            UUID messageId =
                    UUID.fromString(parts[1]);

            return new MessageCursor(
                    createdAt,
                    messageId
            );

        } catch (IllegalArgumentException | DateTimeException ex) {

            throw new ApiException(
                    ErrorCode.INVALID_CURSOR
            );
        }
    }
}