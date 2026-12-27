package com.chat.application.auth.service;

import com.chat.application.auth.dto.request.RegisterRequest;
import com.chat.application.auth.dto.request.SendRegistrationOtpRequest;
import com.chat.application.auth.dto.request.VerifyRegistrationOtpRequest;

import com.chat.application.auth.dto.response.RegisterResponse;
import com.chat.application.auth.dto.response.SendOtpResponse;
import com.chat.application.auth.dto.response.VerifyRegistrationOtpResponse;

import com.chat.application.auth.otp.OtpPurpose;
import com.chat.application.auth.otp.OtpService;

import com.chat.application.auth.token.IssuedVerificationToken;
import com.chat.application.auth.token.VerificationTokenPurpose;
import com.chat.application.auth.token.VerificationTokenService;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.common.util.EmailNormalizer;

import com.chat.application.config.properties.OtpProperties;

import com.chat.application.user.entity.User;
import com.chat.application.user.entity.UserCredential;
import com.chat.application.user.repository.UserRepository;
import com.chat.application.user.repository.UserCredentialRepository;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;

    private final OtpService otpService;
    private final OtpProperties otpProperties;

    private final VerificationTokenService verificationTokenService;

    private final PasswordEncoder passwordEncoder;

    public SendOtpResponse sendOtp(
            SendRegistrationOtpRequest request,
            String ipAddress
    ) {

        String email = EmailNormalizer.normalize(request.email());

        ensureEmailAvailable(email);

        otpService.sendOtp(
                email,
                OtpPurpose.REGISTRATION,
                ipAddress
        );

        return new SendOtpResponse(
                "Verification code sent successfully.",
                otpProperties.ttl().toSeconds(),
                otpProperties.resendCooldown().toSeconds()
        );
    }

    public VerifyRegistrationOtpResponse verifyOtp(
            VerifyRegistrationOtpRequest request
    ) {

        String email = EmailNormalizer.normalize(request.email());

        ensureEmailAvailable(email);

        otpService.verifyOtp(
                email,
                OtpPurpose.REGISTRATION,
                request.otp()
        );

        IssuedVerificationToken issuedToken =
                verificationTokenService.issue(
                        email,
                        VerificationTokenPurpose.REGISTRATION
                );

        return new VerifyRegistrationOtpResponse(
                "Email verified successfully.",
                issuedToken.token(),
                issuedToken.expiresIn()
        );
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = EmailNormalizer.normalize(request.email());

        ensureEmailAvailable(email);

        verificationTokenService.consume(
                email,
                VerificationTokenPurpose.REGISTRATION,
                request.registrationToken()
        );

        String passwordHash =
                passwordEncoder.encode(request.password());

        User user = new User();

        user.setDisplay_name(request.displayName().strip());
        user.setEmail(email);
        user.setEmailVerified(true);

        User savedUser;

        try {

            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateEmailViolation(exception)) {

                throw new ApiException(
                        ErrorCode.EMAIL_ALREADY_EXISTS
                );
            }

            throw exception;
        }

        UserCredential credential = new UserCredential();

        credential.setUser(savedUser);
        credential.setPasswordHash(passwordHash);

        userCredentialRepository.save(credential);

        return new RegisterResponse(
                "Account registered successfully.",
                savedUser.getId(),
                savedUser.getDisplay_name(),
                savedUser.getEmail(),
                savedUser.isEmailVerified()
        );
    }

    private void ensureEmailAvailable(String email) {

        if (userRepository.existsByEmail(email)) {

            throw new ApiException(
                    ErrorCode.EMAIL_ALREADY_EXISTS
            );
        }
    }

    private boolean isDuplicateEmailViolation(
            Throwable exception
    ) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                return "uq_users_email".equals(
                        violation.getConstraintName()
                );
            }

            cause = cause.getCause();
        }

        return false;
    }
}