package com.chat.application.auth.service;

import com.chat.application.auth.dto.response.AuthResponse;
import com.chat.application.auth.entity.RefreshSession;
import com.chat.application.auth.entity.UsedRefreshToken;
import com.chat.application.auth.mapper.AuthUserMapper;
import com.chat.application.auth.repository.RefreshSessionRepository;
import com.chat.application.auth.repository.UsedRefreshTokenRepository;
import com.chat.application.auth.service.result.RefreshResult;
import com.chat.application.auth.token.IssuedAccessToken;
import com.chat.application.auth.token.IssuedRefreshToken;
import com.chat.application.auth.token.JwtService;
import com.chat.application.auth.token.SecureTokenGenerator;
import com.chat.application.auth.token.TokenHasher;
import com.chat.application.user.entity.User;
import com.chat.application.user.enums.UserStatus;

import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshRotationService {

    private final RefreshSessionRepository refreshSessionRepository;
    private final UsedRefreshTokenRepository usedRefreshTokenRepository;
    private final SecureTokenGenerator tokenGenerator;
    private final TokenHasher tokenHasher;
    private final JwtService jwtService;
    private final EntityManager entityManager;

    @Transactional
    public Optional<RefreshResult> rotate(String rawToken) {

        if (rawToken == null
                || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return Optional.empty();
        }

        String tokenHash = tokenHasher.hash(rawToken);

        Optional<RefreshSession> sessionOptional =
                refreshSessionRepository
                        .findByTokenHashForUpdate(tokenHash);

        if (sessionOptional.isEmpty()) {
            handleTokenReuse(tokenHash);
            return Optional.empty();
        }

        RefreshSession session = sessionOptional.get();

        Instant now = Instant.now();

        if (session.getRevokedAt() != null
                || !session.getExpiresAt().isAfter(now)) {
            return Optional.empty();
        }

        User user = session.getUser();

        if (user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            session.setRevokedAt(now);

            return Optional.empty();
        }

        UsedRefreshToken usedToken = new UsedRefreshToken();

        usedToken.setTokenHash(tokenHash);
        usedToken.setRefreshSession(session);

        entityManager.persist(usedToken);

        String newRawToken = tokenGenerator.generate();

        String newTokenHash = tokenHasher.hash(newRawToken);

        session.setTokenHash(newTokenHash);
        session.setLastUsedAt(now);

        IssuedAccessToken accessToken =
                jwtService.generateAccessToken(user);

        IssuedRefreshToken refreshToken =
                new IssuedRefreshToken(
                        newRawToken,
                        session.getExpiresAt()
                );

        AuthResponse authResponse = new AuthResponse(
                accessToken.token(),
                "Bearer",
                accessToken.expiresIn(),
                AuthUserMapper.toResponse(user)
        );

        return Optional.of(
                new RefreshResult(authResponse, refreshToken)
        );
    }

    private void handleTokenReuse(String tokenHash) {

        Optional<UsedRefreshToken> usedTokenOptional =
                usedRefreshTokenRepository.findById(tokenHash);

        if (usedTokenOptional.isEmpty()) {
            return;
        }

        UUID sessionId = usedTokenOptional.get()
                .getRefreshSession()
                .getId();

        refreshSessionRepository
                .findByIdForUpdate(sessionId)
                .ifPresent(session -> {

                    Instant now = Instant.now();

                    if (session.getRevokedAt() == null
                            && session.getExpiresAt().isAfter(now)) {

                        session.setRevokedAt(now);
                    }
                });
    }
}