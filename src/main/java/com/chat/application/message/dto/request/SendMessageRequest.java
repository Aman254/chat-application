package com.chat.application.message.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(

        @NotBlank(message = "Message content is required.")
        @Size(
                max = 4000,
                message = "Message cannot exceed 4000 characters."
        )
        String content

) {
}