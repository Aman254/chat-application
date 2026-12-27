package com.chat.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Display name is required.")
        @Size(
                max = 100,
                message = "Display name must not exceed 100 characters."
        )
        String displayName,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 254, message = "Email is too long.")
        String email,

        @NotBlank(message = "Password is required.")
        @Size(
                min = 15,
                max = 128,
                message = "Password must contain 15 to 128 characters."
        )
        String password,

        @NotBlank(message = "Registration token is required.")
        @Pattern(
                regexp = "^[A-Za-z0-9_-]{43}$",
                message = "Invalid registration token."
        )
        String registrationToken

) {

    @Override
    public String toString() {

        return "RegisterRequest[password=REDACTED, "
                + "registrationToken=REDACTED]";
    }
}