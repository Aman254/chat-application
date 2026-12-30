package com.chat.application.auth.controller;

import com.chat.application.auth.dto.request.LoginRequest;
import com.chat.application.auth.dto.request.RegisterRequest;
import com.chat.application.auth.dto.request.SendRegistrationOtpRequest;
import com.chat.application.auth.dto.request.VerifyRegistrationOtpRequest;

import com.chat.application.auth.dto.response.AuthResponse;
import com.chat.application.auth.dto.response.RegisterResponse;
import com.chat.application.auth.dto.response.SendOtpResponse;
import com.chat.application.auth.dto.response.VerifyRegistrationOtpResponse;
import com.chat.application.auth.dto.request.ForgotPasswordRequest;
import com.chat.application.auth.dto.request.VerifyPasswordResetOtpRequest;
import com.chat.application.auth.dto.request.ResetPasswordRequest;

import com.chat.application.auth.dto.response.VerifyPasswordResetOtpResponse;
import com.chat.application.auth.dto.response.ResetPasswordResponse;

import com.chat.application.auth.service.*;

import com.chat.application.auth.service.result.LoginResult;
import com.chat.application.auth.service.result.RefreshResult;
import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.config.properties.RefreshTokenProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegistrationService registrationService;

    private final LoginService loginService;

    private final RefreshTokenCookieService refreshTokenCookieService;

    private final RefreshRotationService refreshRotationService;

    private final RefreshTokenProperties refreshTokenProperties;

    private final LogoutService logoutService;

    private final PasswordResetService passwordResetService;

    @PostMapping("/register/send-otp")
    public ResponseEntity<SendOtpResponse> sendRegistrationOtp(
            @Valid @RequestBody SendRegistrationOtpRequest request,
            HttpServletRequest servletRequest
    ) {

        String ipAddress = servletRequest.getRemoteAddr();

        SendOtpResponse response =
                registrationService.sendOtp(request, ipAddress);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<VerifyRegistrationOtpResponse> verifyRegistrationOtp(
            @Valid @RequestBody VerifyRegistrationOtpRequest request
    ) {

        VerifyRegistrationOtpResponse response =
                registrationService.verifyOtp(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        RegisterResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResult result = loginService.login(request);

        ResponseCookie refreshCookie =
                refreshTokenCookieService.createCookie(
                        result.refreshToken()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .body(result.authResponse());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            HttpServletRequest request
    ) {

        String rawToken = extractRefreshToken(request);

        RefreshResult result = refreshRotationService
                .rotate(rawToken)
                .orElseThrow(() -> new ApiException(
                        ErrorCode.INVALID_REFRESH_TOKEN
                ));

        ResponseCookie refreshCookie =
                refreshTokenCookieService.createCookie(
                        result.refreshToken()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(result.authResponse());
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request
    ) {

        String rawToken = extractRefreshToken(request);

        logoutService.logout(rawToken);

        ResponseCookie clearCookie =
                refreshTokenCookieService.clearCookie();

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearCookie.toString()
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    @PostMapping("/password/forgot")
    public ResponseEntity<SendOtpResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest
    ) {

        String ipAddress = servletRequest.getRemoteAddr();

        SendOtpResponse response =
                passwordResetService.sendOtp(
                        request,
                        ipAddress
                );

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    @PostMapping("/password/verify-otp")
    public ResponseEntity<VerifyPasswordResetOtpResponse> verifyPasswordResetOtp(
            @Valid @RequestBody VerifyPasswordResetOtpRequest request
    ) {

        VerifyPasswordResetOtpResponse response =
                passwordResetService.verifyOtp(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    @PostMapping("/password/reset")
    public ResponseEntity<ResetPasswordResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

        ResetPasswordResponse response =
                passwordResetService.resetPassword(request);

        ResponseCookie clearCookie =
                refreshTokenCookieService.clearCookie();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearCookie.toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .body(response);
    }

    private String extractRefreshToken(
            HttpServletRequest request
    ) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        String cookieName =
                refreshTokenProperties.cookieName();

        String refreshToken = null;

        for (Cookie cookie : cookies) {

            if (cookieName.equals(cookie.getName())) {

                if (refreshToken != null) {
                    return null;
                }

                refreshToken = cookie.getValue();
            }
        }

        return refreshToken;
    }
}