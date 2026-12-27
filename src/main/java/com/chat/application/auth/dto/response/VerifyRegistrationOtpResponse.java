package com.chat.application.auth.dto.response;

public record VerifyRegistrationOtpResponse(

        String message,

        String registrationToken,

        long expiresIn

) {

    @Override
    public String toString() {

        return "VerifyRegistrationOtpResponse["
                + "registrationToken=REDACTED]";
    }
}