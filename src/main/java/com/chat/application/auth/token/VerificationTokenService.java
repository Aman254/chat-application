package com.chat.application.auth.token;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.common.util.EmailNormalizer;
import com.chat.application.config.properties.VerificationTokenProperties;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class VerificationTokenService {

    private final SecureTokenGenerator tokenGenerator;

    private final TokenHasher tokenHasher;

    private final VerificationTokenRepository tokenRepository;

    private final VerificationTokenProperties properties;

    public IssuedVerificationToken issue(
            String email,
            VerificationTokenPurpose purpose
    ) {

        String normalizedEmail =
                EmailNormalizer.normalize(email);

        Duration ttl = getTtl(purpose);

        for (int attempt = 0; attempt < 3; attempt++) {

            String token = tokenGenerator.generate();

            String tokenHash = tokenHasher.hash(token);

            boolean saved = tokenRepository.save(
                    purpose,
                    tokenHash,
                    normalizedEmail,
                    ttl
            );

            if (saved) {

                return new IssuedVerificationToken(
                        token,
                        ttl.toSeconds()
                );
            }
        }

        throw new IllegalStateException(
                "Failed to issue verification token."
        );
    }

    public void consume(
            String email,
            VerificationTokenPurpose purpose,
            String token
    ) {

        String normalizedEmail =
                EmailNormalizer.normalize(email);

        String tokenHash = tokenHasher.hash(token);

        boolean consumed = tokenRepository.consume(
                purpose,
                tokenHash,
                normalizedEmail
        );

        if (!consumed) {

            throw new ApiException(
                    getInvalidTokenError(purpose)
            );
        }
    }

    private Duration getTtl(
            VerificationTokenPurpose purpose
    ) {

        return switch (purpose) {

            case REGISTRATION -> properties.registrationTtl();

            case PASSWORD_RESET -> properties.passwordResetTtl();
        };
    }

    private ErrorCode getInvalidTokenError(
            VerificationTokenPurpose purpose
    ) {

        return switch (purpose) {

            case REGISTRATION -> ErrorCode.INVALID_REGISTRATION_TOKEN;

            case PASSWORD_RESET -> ErrorCode.INVALID_PASSWORD_RESET_TOKEN;
        };
    }
}