package com.chat.application.auth.otp;

import com.chat.application.config.properties.OtpProperties;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OtpRepository {

    private final StringRedisTemplate redisTemplate;
    private final OtpProperties properties;

    private final DefaultRedisScript<Long> sendScript;
    private final DefaultRedisScript<Long> verifyScript;

    public OtpRepository(
            StringRedisTemplate redisTemplate,
            OtpProperties properties
    ) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;

        this.sendScript = new DefaultRedisScript<>();
        this.sendScript.setLocation(
                new ClassPathResource("redis/otp-send.lua")
        );
        this.sendScript.setResultType(Long.class);

        this.verifyScript = new DefaultRedisScript<>();
        this.verifyScript.setLocation(
                new ClassPathResource("redis/otp-verify.lua")
        );
        this.verifyScript.setResultType(Long.class);
    }

    public OtpSendResult saveOtp(
            String email,
            OtpPurpose purpose,
            String otpHash,
            String ipAddress
    ) {

        List<String> keys = List.of(
                OtpRedisKeys.otp(purpose, email),
                OtpRedisKeys.cooldown(purpose, email),
                OtpRedisKeys.emailSendLimit(email),
                OtpRedisKeys.ipSendLimit(ipAddress)
        );

        Long result = redisTemplate.execute(
                sendScript,
                keys,
                otpHash,
                String.valueOf(properties.ttl().toSeconds()),
                String.valueOf(properties.resendCooldown().toSeconds()),
                String.valueOf(properties.maxSendsPerEmail()),
                String.valueOf(properties.maxSendsPerIp()),
                String.valueOf(properties.rateLimitWindow().toSeconds())
        );

        if (result == null) {
            throw new IllegalStateException(
                    "OTP send script returned no result."
            );
        }

        return switch (result.intValue()) {
            case 0 -> OtpSendResult.SUCCESS;
            case 1 -> OtpSendResult.COOLDOWN_ACTIVE;
            case 2 -> OtpSendResult.EMAIL_RATE_LIMIT_EXCEEDED;
            case 3 -> OtpSendResult.IP_RATE_LIMIT_EXCEEDED;
            default -> throw new IllegalStateException(
                    "Unexpected OTP send result: " + result
            );
        };
    }

    public OtpVerificationResult verifyOtp(
            String email,
            OtpPurpose purpose,
            String otpHash
    ) {

        List<String> keys = List.of(
                OtpRedisKeys.otp(purpose, email),
                OtpRedisKeys.emailVerificationLimit(email)
        );

        Long result = redisTemplate.execute(
                verifyScript,
                keys,
                otpHash,
                String.valueOf(properties.maxAttempts()),
                String.valueOf(properties.maxVerificationsPerEmail()),
                String.valueOf(properties.rateLimitWindow().toSeconds())
        );

        if (result == null) {
            throw new IllegalStateException(
                    "OTP verification script returned no result."
            );
        }

        return switch (result.intValue()) {
            case 0 -> OtpVerificationResult.SUCCESS;
            case 1 -> OtpVerificationResult.INVALID;
            case 2 -> OtpVerificationResult.EXPIRED;
            case 3 -> OtpVerificationResult.ATTEMPTS_EXCEEDED;
            case 4 -> OtpVerificationResult.RATE_LIMIT_EXCEEDED;
            default -> throw new IllegalStateException(
                    "Unexpected OTP verification result: " + result
            );
        };
    }
}