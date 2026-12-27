package com.chat.application.auth.token;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class TokenHasher {

    private static final String ALGORITHM = "SHA-256";

    public String hash(String token) {
        try {
            MessageDigest messageDigest =
                    MessageDigest.getInstance(ALGORITHM);

            byte[] digest = messageDigest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Failed to hash security token.",
                    exception
            );
        }
    }
}
