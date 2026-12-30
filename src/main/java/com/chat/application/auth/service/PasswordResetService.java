package com.chat.application.auth.service;

import com.chat.application.auth.dto.request.ForgotPasswordRequest;
import com.chat.application.auth.dto.request.VerifyPasswordResetOtpRequest;
import com.chat.application.auth.dto.request.ResetPasswordRequest;

import com.chat.application.auth.dto.response.SendOtpResponse;
import com.chat.application.auth.dto.response.VerifyPasswordResetOtpResponse;
import com.chat.application.auth.dto.response.ResetPasswordResponse;

import com.chat.application.auth.otp.OtpPurpose;
import com.chat.application.auth.otp.OtpService;

import com.chat.application.auth.token.IssuedVerificationToken;
import com.chat.application.auth.token.VerificationTokenPurpose;
import com.chat.application.auth.token.VerificationTokenService;

import com.chat.application.auth.repository.RefreshSessionRepository;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.common.util.EmailNormalizer;

import com.chat.application.config.properties.OtpProperties;

import com.chat.application.user.entity.User;
import com.chat.application.user.entity.UserCredential;
import com.chat.application.user.enums.UserStatus;
import com.chat.application.user.repository.UserRepository;
import com.chat.application.user.repository.UserCredentialRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;

    private final UserCredentialRepository userCredentialRepository;

    private final RefreshSessionRepository refreshSessionRepository;

    private final OtpService otpService;

    private final VerificationTokenService verificationTokenService;

    private final OtpProperties otpProperties;

    private final PasswordEncoder passwordEncoder;


    public SendOtpResponse sendOtp(
            ForgotPasswordRequest request,
            String ipAddress
    ) {

        String email = EmailNormalizer.normalize(
                request.email()
        );

        boolean eligibleAccount =
                findEligibleUser(email).isPresent();

        try {

            otpService.sendOtp(
                    email,
                    OtpPurpose.PASSWORD_RESET,
                    ipAddress,
                    eligibleAccount
            );

        } catch (ApiException exception) {

            if (exception.getErrorCode()
                    != ErrorCode.EMAIL_DELIVERY_FAILED) {

                throw exception;
            }

            log.warn("Password recovery email delivery failed.");
        }

        return new SendOtpResponse(
                "If an eligible account exists, a password reset code will be sent.",
                otpProperties.ttl().toSeconds(),
                otpProperties.resendCooldown().toSeconds()
        );
    }


    public VerifyPasswordResetOtpResponse verifyOtp(
            VerifyPasswordResetOtpRequest request
    ) {

        String email = EmailNormalizer.normalize(
                request.email()
        );

        otpService.verifyOtp(
                email,
                OtpPurpose.PASSWORD_RESET,
                request.otp()
        );

        findEligibleUser(email)
                .orElseThrow(() -> new ApiException(
                        ErrorCode.INVALID_OTP
                ));

        IssuedVerificationToken issuedToken =
                verificationTokenService.issue(
                        email,
                        VerificationTokenPurpose.PASSWORD_RESET
                );

        return new VerifyPasswordResetOtpResponse(
                "OTP verified successfully.",
                issuedToken.token(),
                issuedToken.expiresIn()
        );
    }


    @Transactional
    public ResetPasswordResponse resetPassword(
            ResetPasswordRequest request
    ) {

        String email = EmailNormalizer.normalize(
                request.email()
        );

        User user = findEligibleUser(email)
                .orElseThrow(() -> new ApiException(
                        ErrorCode.INVALID_PASSWORD_RESET_TOKEN
                ));

        UserCredential credential =
                userCredentialRepository
                        .findByUserIdForUpdate(user.getId())
                        .orElseThrow(() -> new ApiException(
                                ErrorCode.INVALID_PASSWORD_RESET_TOKEN
                        ));

        verificationTokenService.consume(
                email,
                VerificationTokenPurpose.PASSWORD_RESET,
                request.resetToken()
        );

        String passwordHash = passwordEncoder.encode(
                request.newPassword()
        );

        Instant now = Instant.now();

        credential.setPasswordHash(passwordHash);

        credential.setPasswordChangedAt(now);

        userCredentialRepository.save(credential);

        int revokedSessions =
                refreshSessionRepository.revokeAllByUserId(
                        user.getId(),
                        now
                );

        log.info(
                "Password reset successful. userId={}, revokedSessions={}",
                user.getId(),
                revokedSessions
        );

        return new ResetPasswordResponse(
                "Password reset successfully."
        );
    }


    private Optional<User> findEligibleUser(
            String email
    ) {

        return userRepository.findByEmail(email)
                .filter(user ->
                        user.getStatus() == UserStatus.ACTIVE
                )
                .filter(User::isEmailVerified)
                .filter(user ->
                        userCredentialRepository.existsById(
                                user.getId()
                        )
                );
    }
}