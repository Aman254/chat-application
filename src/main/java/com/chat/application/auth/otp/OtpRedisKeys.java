package com.chat.application.auth.otp;

public final class OtpRedisKeys {

    private static final String PREFIX = "chat:auth:";

    private OtpRedisKeys() {
    }

    public static String otp(
            OtpPurpose purpose,
            String email
    ) {
        return PREFIX + "otp:"
                + purpose.name() + ":" + email;
    }

    public static String cooldown(
            OtpPurpose purpose,
            String email
    ) {
        return PREFIX + "otp:cooldown:"
                + purpose.name() + ":" + email;
    }

    public static String emailSendLimit(String email) {

        return PREFIX + "otp:limit:send:email:"
                + email;
    }

    public static String ipSendLimit(String ipAddress) {

        return PREFIX + "otp:limit:send:ip:"
                + ipAddress;
    }

    public static String emailVerificationLimit(
            String email
    ) {
        return PREFIX + "otp:limit:verify:email:"
                + email;
    }
}