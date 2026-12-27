package com.chat.application.auth.token;

import java.time.Instant;

public record IssuedRefreshToken(

        String token,

        Instant expiresAt
) {
    @Override
    public String toString() {

        return "IssuedRefreshToken[token=REDACTED, "
                + "expiresAt=" + expiresAt + "]";
    }
}
