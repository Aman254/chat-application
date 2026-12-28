package com.chat.application.auth.service;

import com.chat.application.auth.entity.RefreshSession;
import com.chat.application.auth.repository.RefreshSessionRepository;
import com.chat.application.auth.repository.UsedRefreshTokenRepository;
import com.chat.application.auth.token.TokenHasher;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final RefreshSessionRepository refreshSessionRepository;
    private final TokenHasher tokenHasher;
    private final UsedRefreshTokenRepository usedRefreshTokenRepository;

    @Transactional
    public void logout(String rawToken) {

        if (rawToken == null
                || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return;
        }

        String tokenHash = tokenHasher.hash(rawToken);

        Optional<RefreshSession> sessionOptional =
                refreshSessionRepository
                        .findByTokenHashForUpdate(tokenHash);

        if (sessionOptional.isEmpty()) {

            sessionOptional = usedRefreshTokenRepository
                    .findById(tokenHash)
                    .flatMap(usedToken ->
                            refreshSessionRepository.findByIdForUpdate(
                                    usedToken.getRefreshSession().getId()
                            )
                    );
        }

        sessionOptional.ifPresent(session -> {

            if (session.getRevokedAt() == null) {

                session.setRevokedAt(Instant.now());
            }
        });
    }
}