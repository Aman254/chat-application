package com.chat.application.auth.service;

import com.chat.application.auth.entity.RefreshSession;
import com.chat.application.auth.repository.RefreshSessionRepository;

import com.chat.application.auth.token.IssuedRefreshToken;
import com.chat.application.auth.token.SecureTokenGenerator;
import com.chat.application.auth.token.TokenHasher;

import com.chat.application.config.properties.RefreshTokenProperties;

import com.chat.application.user.entity.User;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshSessionRepository refreshSessionRepository;

    private final SecureTokenGenerator tokenGenerator;

    private final TokenHasher tokenHasher;

    private final RefreshTokenProperties refreshTokenProperties;

    @Transactional
    public IssuedRefreshToken createSession(User user) {

        String refreshToken = tokenGenerator.generate();

        String tokenHash = tokenHasher.hash(refreshToken);

        Instant expiresAt = Instant.now()
                .plus(refreshTokenProperties.ttl());

        RefreshSession session = new RefreshSession();

        session.setUser(user);
        session.setTokenHash(tokenHash);
        session.setExpiresAt(expiresAt);

        refreshSessionRepository.save(session);

        return new IssuedRefreshToken(
                refreshToken,
                expiresAt
        );
    }
}