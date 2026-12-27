package com.chat.application.email;

import com.chat.application.email.service.EmailService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatCode;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(
        named = "RUN_EMAIL_SMOKE_TEST",
        matches = "true"
)
class ResendEmailServiceTest {

    @Autowired
    private EmailService emailService;

    @Test
    void shouldSendEmailSuccessfully() {

        String recipient = System.getenv("TEST_EMAIL_RECIPIENT");

        assertThatCode(() -> emailService.sendEmail(
                recipient,
                "Chat Application - Email Test",
                """
                        <h2>Email integration successful!</h2>
                        <p>Your chat application can now send emails.</p>
                        <p>Your sample verification code is: <b>123456</b></p>
                        """
        )).doesNotThrowAnyException();
    }
}