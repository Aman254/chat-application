package com.chat.application.auth.token;

public record IssuedAccessToken(
        String token,

        long expiresIn
) {
    @Override
    public String toString() {

        return "IssuedAccessToken[token=REDACTED, "
                + "expiresIn=" + expiresIn + "]";
    }
}
