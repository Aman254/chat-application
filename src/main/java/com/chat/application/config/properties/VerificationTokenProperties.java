package com.chat.application.config.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(
        prefix = "app.security.verification-token"
)
public record VerificationTokenProperties(
        @NotNull Duration registrationTtl,

        @NotNull Duration passwordResetTtl
) {

    public VerificationTokenProperties {
        validateDuration(registrationTtl);
        validateDuration(passwordResetTtl);
    }

    private static void validateDuration(Duration duration) {

        if (duration == null
                || duration.isZero()
                || duration.isNegative()
        ) {
            throw new IllegalArgumentException(
                    "Verification token TTL must be positive."
            );
        }
    }
}
