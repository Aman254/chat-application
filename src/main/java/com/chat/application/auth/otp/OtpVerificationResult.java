package com.chat.application.auth.otp;

public enum OtpVerificationResult {

    SUCCESS,
    INVALID,
    EXPIRED,
    ATTEMPTS_EXCEEDED,
    RATE_LIMIT_EXCEEDED

}