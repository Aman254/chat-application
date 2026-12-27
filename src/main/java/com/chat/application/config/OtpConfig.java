package com.chat.application.config;

import com.chat.application.config.properties.OtpProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(OtpProperties.class)
public class OtpConfig {

    @Bean
    public SecretKey otpSecretKey(OtpProperties properties) {

        byte[] keyBytes = Base64.getDecoder()
                .decode(properties.secret());

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "OTP secret must be at least 256 bits."
            );
        }
        validateDuration(properties.ttl(), "OTP TTL");

        validateDuration(
                properties.resendCooldown(),
                "OTP resend cooldown"
        );
        validateDuration(
                properties.rateLimitWindow(),
                "OTP rate limit window"
        );

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    private void validateDuration(
            Duration duration,
            String propertyName
    ) {
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalStateException(
                    propertyName + " must be positive."
            );
        }
    }
}
