package com.chat.application.auth.token;

public final class VerificationTokenRedisKeys {
    private static final String PREFIX = "chat:auth:token";

    private VerificationTokenRedisKeys() {

    }

    public static String token(
            VerificationTokenPurpose purpose,
            String tokenHash
    ) {

        return PREFIX + purpose.name() + ":" + tokenHash;

    }
}
