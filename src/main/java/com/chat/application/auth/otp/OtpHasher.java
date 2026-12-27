package com.chat.application.auth.otp;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Component
public class OtpHasher {
    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKey secretKey;

    public OtpHasher(@Qualifier("otpSecretKey") SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public String hash(
            String email,
            OtpPurpose purpose,
            String otp
    ) {
        String payload = purpose.name()
                + ":" + email
                + ":" + otp;

        try {
            Mac mac = Mac.getInstance(ALGORITHM);

            mac.init(secretKey);

            byte[] digest = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(digest);
            
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Failed to generate OTP hash.",
                    exception
            );
        }
    }
}
