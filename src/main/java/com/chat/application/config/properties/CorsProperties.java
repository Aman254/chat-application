package com.chat.application.config.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app.security.cors")
public record CorsProperties(
        List<@NotBlank String> allowedOrigins
) {
}
