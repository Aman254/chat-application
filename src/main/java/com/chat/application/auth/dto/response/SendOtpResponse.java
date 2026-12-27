package com.chat.application.auth.dto.response;

public record SendOtpResponse(
        String message,

        long expiresIn,

        long resendAfter

) {
}
