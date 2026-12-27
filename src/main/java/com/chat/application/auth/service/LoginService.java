package com.chat.application.auth.service;

import com.chat.application.auth.dto.request.LoginRequest;
import com.chat.application.auth.dto.response.AuthResponse;
import com.chat.application.auth.mapper.AuthUserMapper;
import com.chat.application.auth.service.result.LoginResult;
import com.chat.application.auth.token.IssuedAccessToken;
import com.chat.application.auth.token.IssuedRefreshToken;
import com.chat.application.auth.token.JwtService;
import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.common.util.EmailNormalizer;
import com.chat.application.user.entity.User;
import com.chat.application.user.entity.UserCredential;
import com.chat.application.user.enums.UserStatus;
import com.chat.application.user.repository.UserCredentialRepository;
import com.chat.application.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class LoginService {

    private final UserRepository userRepository;

    private final UserCredentialRepository userCredentialRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final String dummyPasswordHash;

    public LoginService(
            UserRepository userRepository,
            UserCredentialRepository userCredentialRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {

        this.userRepository = userRepository;
        this.userCredentialRepository = userCredentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;

        this.dummyPasswordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );
    }

    public LoginResult login(LoginRequest request) {
        String email = EmailNormalizer.normalize(
                request.email()
        );

        User user = userRepository.findByEmail(email)
                .orElse(null);

        UserCredential credential = user == null ? null : userCredentialRepository.findById(user.getId())
                .orElse(null);

        String passwordHash = credential == null
                ? dummyPasswordHash
                : credential.getPasswordHash();

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                passwordHash
        );

        if (user == null || credential == null || !passwordMatches) {
            throw new ApiException(
                    ErrorCode.INVALID_CREDENTIALS
            );
        }

        validateAccount(user);

        user.setLastLoginAt(Instant.now());

        IssuedAccessToken accessToken = jwtService.generateAccessToken(user);

        IssuedRefreshToken refreshToken = refreshTokenService.createSession(user);

        AuthResponse authResponse = new AuthResponse(
                accessToken.token(),
                "Bearer",
                accessToken.expiresIn(),
                AuthUserMapper.toResponse(user)
        );

        return new LoginResult(
                authResponse,
                refreshToken
        );
    }

    private void validateAccount(User user) {

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new ApiException(
                    ErrorCode.ACCOUNT_INACTIVE
            );
        }

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new ApiException(
                    ErrorCode.ACCOUNT_SUSPENDED
            );
        }

        if (!user.isEmailVerified()) {
            throw new ApiException(
                    ErrorCode.EMAIL_NOT_VERIFIED
            );
        }
    }
}
