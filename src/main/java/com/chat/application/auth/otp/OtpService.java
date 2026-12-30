package com.chat.application.auth.otp;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.common.util.EmailNormalizer;
import com.chat.application.config.properties.OtpProperties;
import com.chat.application.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpGenerator otpGenerator;
    private final OtpHasher otpHasher;
    private final OtpRepository otpRepository;
    private final OtpProperties properties;
    private final EmailService emailService;

    public void sendOtp(
            String email,
            OtpPurpose purpose,
            String ipAddress
    ) {
        sendOtp(email, purpose, ipAddress, true);
    }

    public void sendOtp(
            String email,
            OtpPurpose purpose,
            String ipAddress,
            boolean deliverEmail
    ) {

        String normalizedEmail =
                EmailNormalizer.normalize(email);

        String otp = otpGenerator.generate();

        String otpHash = otpHasher.hash(
                normalizedEmail,
                purpose,
                otp
        );

        OtpSendResult result = otpRepository.saveOtp(
                normalizedEmail,
                purpose,
                otpHash,
                ipAddress
        );

        switch (result) {

            case SUCCESS -> {
                // Continue
            }

            case COOLDOWN_ACTIVE -> throw new ApiException(
                    ErrorCode.RATE_LIMIT_EXCEEDED,
                    "Please wait before requesting another code."
            );

            case EMAIL_RATE_LIMIT_EXCEEDED,
                 IP_RATE_LIMIT_EXCEEDED -> throw new ApiException(
                    ErrorCode.RATE_LIMIT_EXCEEDED
            );
        }

        if (deliverEmail) {

            emailService.sendEmail(
                    normalizedEmail,
                    getSubject(purpose),
                    buildEmailHtml(otp, purpose)
            );
        }
    }

    public void verifyOtp(
            String email,
            OtpPurpose purpose,
            String otp
    ) {
        String normalizedEmail = EmailNormalizer.normalize(email);

        String otpHash = otpHasher.hash(
                normalizedEmail,
                purpose,
                otp
        );

        OtpVerificationResult result = otpRepository.verifyOtp(
                normalizedEmail,
                purpose,
                otpHash
        );

        switch (result) {
            case SUCCESS -> {
                // OTP verified and consumed
            }
            case INVALID -> throw new ApiException(
                    ErrorCode.INVALID_OTP
            );
            case EXPIRED -> throw new ApiException(
                    ErrorCode.OTP_EXPIRED
            );

            case ATTEMPTS_EXCEEDED -> throw new ApiException(
                    ErrorCode.OTP_ATTEMPTS_EXCEEDED
            );

            case RATE_LIMIT_EXCEEDED -> throw new ApiException(
                    ErrorCode.RATE_LIMIT_EXCEEDED
            );
        }
    }

    private String getSubject(OtpPurpose purpose) {
        return switch (purpose) {
            case REGISTRATION -> "Verify your email address";

            case PASSWORD_RESET -> "Reset your password";
        };
    }

    private String buildEmailHtml(
            String otp,
            OtpPurpose purpose

    ) {
        String heading = getSubject(purpose);
        return """
                <div style="font-family: Arial, sans-serif;
                            max-width: 480px; margin: auto;">
                
                    <h2>Chatlify</h2>
                
                    <h3>%s</h3>
                
                    <p>Use the following verification code:</p>
                
                    <div style="font-size: 32px;
                                font-weight: bold;
                                letter-spacing: 8px;
                                padding: 20px 0;">
                        %s
                    </div>
                
                    <p>This code expires in %d minutes.</p>
                
                    <p>Do not share this code with anyone.</p>
                
                    <p>If you did not request this code,
                       you can safely ignore this email.</p>
                
                </div>
                """.formatted(
                heading,
                otp,
                properties.ttl().toMinutes()
        );

    }
}
