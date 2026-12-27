package com.chat.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyRegistrationOtpRequest(

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 254, message = "Email is too long.")
        String email,

        @NotBlank(message = "Verification code is required.")
        @Pattern(
                regexp = "^[0-9]{6}$",
                message = "Verification code must contain 6 digits."
        )
        String otp

) {

    @Override
    public String toString() {

        return "VerifyRegistrationOtpRequest[otp=REDACTED]";
    }
}