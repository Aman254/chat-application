package com.chat.application.config.properties;

import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.security.otp")
public record OtpProperties(

        @NotBlank
        String secret,

        @Min(6)
        @Max(8)
        int length,

        @NotNull
        Duration ttl,

        @NotNull
        Duration resendCooldown,

        @Positive
        int maxAttempts,

        @Positive
        int maxSendsPerEmail,

        @Positive
        int maxSendsPerIp,

        @Positive
        int maxVerificationsPerEmail,

        @NotNull
        Duration rateLimitWindow

) {
    @Override
    public String toString() {
        return "OtpProperties[secret=REDACTED]";
    }
}
