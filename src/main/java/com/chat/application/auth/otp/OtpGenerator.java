package com.chat.application.auth.otp;

import com.chat.application.config.properties.OtpProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@RequiredArgsConstructor
@Component
public class OtpGenerator {

    private final OtpProperties properties;

    private final SecureRandom secureRandom =
            new SecureRandom();

    public String generate() {
        StringBuilder otp = new StringBuilder(
                properties.length()
        );

        for (int i = 0; i < properties.length(); i++) {
            otp.append(secureRandom.nextInt(10));
        }
        return otp.toString();
    }
}
