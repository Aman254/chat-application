package com.chat.application.auth.dto.response;

public record VerifyPasswordResetOtpResponse(

        String message,

        String resetToken,

        long expiresIn

) {
}