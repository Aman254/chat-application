package com.chat.application.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.security.refresh-token")
public record RefreshTokenProperties(

        @NotNull
        Duration ttl,

        @NotBlank
        String cookieName,

        boolean cookieSecure,

        @NotBlank
        @Pattern(regexp = "Strict|Lax|None")
        String cookieSameSite,

        @NotBlank
        String cookiePath

) {

    public RefreshTokenProperties {

        if (ttl == null || ttl.isZero() || ttl.isNegative()) {

            throw new IllegalArgumentException(
                    "Refresh token TTL must be positive."
            );
        }

        if ("None".equals(cookieSameSite) && !cookieSecure) {

            throw new IllegalArgumentException(
                    "SameSite=None requires Secure cookies."
            );
        }
    }
}