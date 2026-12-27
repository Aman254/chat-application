package com.chat.application.auth.token;

public record IssuedVerificationToken(

        String token,

        long expiresIn

) {

    @Override
    public String toString() {

        return "IssuedVerificationToken[token=REDACTED, "
                + "expiresIn=" + expiresIn + "]";
    }
}