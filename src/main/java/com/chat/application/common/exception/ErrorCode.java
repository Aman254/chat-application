package com.chat.application.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Common errors

    BAD_REQUEST(
            HttpStatus.BAD_REQUEST,
            "Invalid request."),

    VALIDATION_FAILED(
            HttpStatus.BAD_REQUEST,
            "Request validation failed."),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "Authentication is required."
    ),
    ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "Access denied."
    ),
    RESOURCE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Requested resource was not found."
    ),
    RATE_LIMIT_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Too many requests. Please try again later."
    ),
    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred."
    ),
    // Authentication errors

    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "An account with this email already exits."
    ),
    INVALID_CREDENTIALS(
            HttpStatus.UNAUTHORIZED,
            "Invalid email or password."
    ),
    INVALID_OTP(
            HttpStatus.BAD_REQUEST,
            "Invalid verification code."
    ),
    INVALID_WEBSOCKET_TICKET(
            HttpStatus.UNAUTHORIZED,
            "Invalid or expired WebSocket ticket."
    ),

    WEBSOCKET_TICKET_CREATION_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Failed to create WebSocket ticket."
    ),
    OTP_EXPIRED(
            HttpStatus.BAD_REQUEST,
            "Verification code had expired"
    ),
    INVALID_REGISTRATION_TOKEN(
            HttpStatus.BAD_REQUEST,
            "Invalid or expired registration token."
    ),
    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "Invalid pr expired refresh token."
    ),
    ACCOUNT_INACTIVE(
            HttpStatus.FORBIDDEN,
            "Your account in inactive."
    ),
    ACCOUNT_SUSPENDED(
            HttpStatus.FORBIDDEN,
            "Your account has been suspended."
    ),
    METHOD_NOT_ALLOWED(
            HttpStatus.METHOD_NOT_ALLOWED,
            "HTTP method is not supported for this endpoint."
    ),
    UNSUPPORTED_MEDIA_TYPE(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Request content type is not supported."
    ),
    OTP_ATTEMPTS_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Maximum verification attempts exceeded. Request a new code."
    ),
    INVALID_PASSWORD_RESET_TOKEN(
            HttpStatus.BAD_REQUEST,
            "Invalid or expired password reset token."
    ),
    EMAIL_NOT_VERIFIED(
            HttpStatus.FORBIDDEN,
            "Email address has not been verified."
    ),
    EMAIL_DELIVERY_FAILED(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Unable to send email. Please try again later."
    ),
    SELF_CONVERSATION_NOT_ALLOWED(
            HttpStatus.BAD_REQUEST,
            "You cannot start a conversation with yourself."
    ),

    RECIPIENT_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "The requested recipient was not found."
    ),
    INVALID_CURSOR(
            HttpStatus.BAD_REQUEST,
            "Invalid pagination cursor."
    ),

    INVALID_PAGE_SIZE(
            HttpStatus.BAD_REQUEST,
            "Page size must be between 1 and 100."
    ),
    CONVERSATION_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "The requested conversation was not found."
    );

    private final HttpStatus status;

    private final String message;
}
