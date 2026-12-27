package com.chat.application.auth.otp;

public enum OtpSendResult {

    SUCCESS,
    COOLDOWN_ACTIVE,
    EMAIL_RATE_LIMIT_EXCEEDED,
    IP_RATE_LIMIT_EXCEEDED

}