package com.chat.application.auth.service;

import com.chat.application.auth.token.IssuedRefreshToken;
import com.chat.application.config.properties.RefreshTokenProperties;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenCookieService {

    private final RefreshTokenProperties refreshTokenProperties;

    public ResponseCookie createCookie(
            IssuedRefreshToken issuedRefreshToken
    ) {

        Duration remainingLifetime = Duration.between(
                Instant.now(),
                issuedRefreshToken.expiresAt()
        );

        if (remainingLifetime.isNegative()) {

            remainingLifetime = Duration.ZERO;
        }

        return ResponseCookie
                .from(
                        refreshTokenProperties.cookieName(),
                        issuedRefreshToken.token()
                )
                .httpOnly(true)
                .secure(refreshTokenProperties.cookieSecure())
                .sameSite(refreshTokenProperties.cookieSameSite())
                .path(refreshTokenProperties.cookiePath())
                .maxAge(remainingLifetime)
                .build();
    }

    public ResponseCookie clearCookie() {

        return ResponseCookie
                .from(
                        refreshTokenProperties.cookieName(),
                        ""
                )
                .httpOnly(true)
                .secure(refreshTokenProperties.cookieSecure())
                .sameSite(refreshTokenProperties.cookieSameSite())
                .path(refreshTokenProperties.cookiePath())
                .maxAge(Duration.ZERO)
                .build();
    }
}