package com.chat.application.auth.controller;

import com.chat.application.auth.dto.request.LoginRequest;
import com.chat.application.auth.dto.request.RegisterRequest;
import com.chat.application.auth.dto.request.SendRegistrationOtpRequest;
import com.chat.application.auth.dto.request.VerifyRegistrationOtpRequest;

import com.chat.application.auth.dto.response.AuthResponse;
import com.chat.application.auth.dto.response.RegisterResponse;
import com.chat.application.auth.dto.response.SendOtpResponse;
import com.chat.application.auth.dto.response.VerifyRegistrationOtpResponse;

import com.chat.application.auth.service.LoginService;
import com.chat.application.auth.service.RefreshTokenCookieService;
import com.chat.application.auth.service.RefreshTokenService;
import com.chat.application.auth.service.RegistrationService;

import com.chat.application.auth.service.result.LoginResult;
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
}