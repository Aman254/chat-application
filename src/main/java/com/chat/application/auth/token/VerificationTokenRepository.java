package com.chat.application.auth.token;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;

@Repository
public class VerificationTokenRepository {

    private final StringRedisTemplate redisTemplate;

    private final DefaultRedisScript<Long> consumeScript;

    public VerificationTokenRepository(
            StringRedisTemplate redisTemplate
    ) {

        this.redisTemplate = redisTemplate;

        this.consumeScript = new DefaultRedisScript<>();

        this.consumeScript.setLocation(
                new ClassPathResource(
                        "redis/verification-token-consume.lua"
                )
        );

        this.consumeScript.setResultType(Long.class);
    }

    public boolean save(
            VerificationTokenPurpose purpose,
            String tokenHash,
            String email,
            Duration ttl
    ) {

        String key = VerificationTokenRedisKeys.token(
                purpose,
                tokenHash
        );

        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, email, ttl);

        return Boolean.TRUE.equals(result);
    }

    public boolean consume(
            VerificationTokenPurpose purpose,
            String tokenHash,
            String email
    ) {

        String key = VerificationTokenRedisKeys.token(
                purpose,
                tokenHash
        );

        Long result = redisTemplate.execute(
                consumeScript,
                List.of(key),
                email
        );

        if (result == null) {

            throw new IllegalStateException(
                    "Verification token script returned no result."
            );
        }

        return switch (result.intValue()) {

            case 0 -> false;

            case 1 -> true;

            default -> throw new IllegalStateException(
                    "Unexpected token consumption result: " + result
            );
        };
    }
}