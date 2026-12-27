package com.chat.application.auth.otp;

import com.chat.application.config.properties.OtpProperties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class OtpRepositoryTest {

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private OtpHasher otpHasher;

    @Autowired
    private OtpProperties properties;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final OtpPurpose PURPOSE =
            OtpPurpose.REGISTRATION;

    private String email;
    private String ipAddress;
    private String correctHash;
    private String incorrectHash;

    @BeforeEach
    void setUp() {

        String identifier = UUID.randomUUID().toString();

        email = identifier + "@example.com";
        ipAddress = "test-ip-" + identifier;

        correctHash = otpHasher.hash(
                email, PURPOSE, "123456"
        );

        incorrectHash = otpHasher.hash(
                email, PURPOSE, "654321"
        );
    }

    private void saveOtp() {

        OtpSendResult result = otpRepository.saveOtp(
                email,
                PURPOSE,
                correctHash,
                ipAddress
        );

        assertThat(result)
                .isEqualTo(OtpSendResult.SUCCESS);
    }

    @Test
    void shouldVerifyOtpAndPreventReuse() {

        saveOtp();

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(OtpVerificationResult.SUCCESS);

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(OtpVerificationResult.EXPIRED);
    }

    @Test
    void shouldRejectOtpAfterMaximumAttempts() {

        saveOtp();

        for (int i = 1; i < properties.maxAttempts(); i++) {

            assertThat(
                    otpRepository.verifyOtp(
                            email, PURPOSE, incorrectHash
                    )
            ).isEqualTo(OtpVerificationResult.INVALID);
        }

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, incorrectHash
                )
        ).isEqualTo(
                OtpVerificationResult.ATTEMPTS_EXCEEDED
        );

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(
                OtpVerificationResult.ATTEMPTS_EXCEEDED
        );
    }

    @Test
    void shouldRejectExpiredOtp() {

        saveOtp();

        String key = OtpRedisKeys.otp(PURPOSE, email);

        assertThat(redisTemplate.getExpire(key))
                .isPositive()
                .isLessThanOrEqualTo(
                        properties.ttl().toSeconds()
                );

        redisTemplate.expire(key, Duration.ZERO);

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(OtpVerificationResult.EXPIRED);
    }

    @Test
    void shouldEnforceResendCooldown() {

        saveOtp();

        assertThat(
                otpRepository.saveOtp(
                        email,
                        PURPOSE,
                        incorrectHash,
                        ipAddress
                )
        ).isEqualTo(OtpSendResult.COOLDOWN_ACTIVE);

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(OtpVerificationResult.SUCCESS);
    }

    @Test
    void shouldEnforceEmailSendRateLimit() {

        for (int i = 0; i < properties.maxSendsPerEmail(); i++) {

            saveOtp();

            redisTemplate.delete(
                    OtpRedisKeys.cooldown(PURPOSE, email)
            );
        }

        assertThat(
                otpRepository.saveOtp(
                        email,
                        PURPOSE,
                        correctHash,
                        ipAddress
                )
        ).isEqualTo(
                OtpSendResult.EMAIL_RATE_LIMIT_EXCEEDED
        );
    }

    @Test
    void shouldEnforceIpSendRateLimit() {

        for (int i = 0; i < properties.maxSendsPerIp(); i++) {

            String uniqueEmail =
                    UUID.randomUUID() + "@example.com";

            assertThat(
                    otpRepository.saveOtp(
                            uniqueEmail,
                            PURPOSE,
                            correctHash,
                            ipAddress
                    )
            ).isEqualTo(OtpSendResult.SUCCESS);
        }

        assertThat(
                otpRepository.saveOtp(
                        email,
                        PURPOSE,
                        correctHash,
                        ipAddress
                )
        ).isEqualTo(
                OtpSendResult.IP_RATE_LIMIT_EXCEEDED
        );
    }

    @Test
    void shouldEnforceVerificationRateLimit() {

        for (int i = 0;
             i < properties.maxVerificationsPerEmail();
             i++) {

            assertThat(
                    otpRepository.verifyOtp(
                            email, PURPOSE, incorrectHash
                    )
            ).isEqualTo(OtpVerificationResult.EXPIRED);
        }

        assertThat(
                otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                )
        ).isEqualTo(
                OtpVerificationResult.RATE_LIMIT_EXCEEDED
        );
    }

    @Test
    void shouldAllowOnlyOneConcurrentVerification()
            throws Exception {

        saveOtp();

        CountDownLatch startSignal = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var firstRequest = executor.submit(() -> {

                startSignal.await();

                return otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                );
            });

            var secondRequest = executor.submit(() -> {

                startSignal.await();

                return otpRepository.verifyOtp(
                        email, PURPOSE, correctHash
                );
            });

            startSignal.countDown();

            assertThat(
                    java.util.List.of(
                            firstRequest.get(),
                            secondRequest.get()
                    )
            ).containsExactlyInAnyOrder(
                    OtpVerificationResult.SUCCESS,
                    OtpVerificationResult.EXPIRED
            );
        }
    }
}