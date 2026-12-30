package com.chat.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record ResetPasswordRequest(

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{43}")
        String resetToken,

        @NotBlank
        @Size(min = 15, max = 128)
        String newPassword

) {
}