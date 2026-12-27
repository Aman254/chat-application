package com.chat.application.auth;

import com.chat.application.auth.token.IssuedVerificationToken;
import com.chat.application.auth.token.TokenHasher;
import com.chat.application.auth.token.VerificationTokenPurpose;
import com.chat.application.auth.token.VerificationTokenRedisKeys;
import com.chat.application.auth.token.VerificationTokenService;

import com.chat.application.user.entity.User;
import com.chat.application.user.repository.UserRepository;
import com.chat.application.user.repository.UserCredentialRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RegistrationIntegrationTest {

    private static final String REGISTER_URL =
            "/api/v1/auth/register";

    private static final String PASSWORD =
            "ChatlifyTestPassword@123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserCredentialRepository userCredentialRepository;

    @Autowired
    private VerificationTokenService verificationTokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private TokenHasher tokenHasher;

    private String email;

    @BeforeEach
    void setUp() {

        email = UUID.randomUUID() + "@example.com";
    }

    @AfterEach
    void cleanUp() {

        userRepository.findByEmail(email)
                .ifPresent(userRepository::delete);
    }

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        String token = issueRegistrationToken(email);

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, token)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.emailVerified").value(true))
                .andExpect(jsonPath("$.userId").isNotEmpty());

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        var credential = userCredentialRepository
                .findById(user.getId())
                .orElseThrow();

        assertThat(user.getDisplay_name())
                .isEqualTo("Test User");

        assertThat(user.isEmailVerified())
                .isTrue();

        assertThat(credential.getPasswordHash())
                .startsWith("$argon2id$")
                .isNotEqualTo(PASSWORD);

        assertThat(passwordEncoder.matches(
                PASSWORD,
                credential.getPasswordHash()
        )).isTrue();
    }

    @Test
    void shouldRejectInvalidRegistrationToken() throws Exception {

        String invalidToken = "a".repeat(43);

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, invalidToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REGISTRATION_TOKEN"));

        assertThat(userRepository.existsByEmail(email))
                .isFalse();
    }

    @Test
    void shouldRejectExpiredRegistrationToken() throws Exception {

        String token = issueRegistrationToken(email);

        String key = VerificationTokenRedisKeys.token(
                VerificationTokenPurpose.REGISTRATION,
                tokenHasher.hash(token)
        );

        redisTemplate.expire(key, Duration.ZERO);

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REGISTRATION_TOKEN"));

        assertThat(userRepository.existsByEmail(email))
                .isFalse();
    }

    @Test
    void shouldRejectTokenIssuedForDifferentEmail() throws Exception {

        String token = issueRegistrationToken(email);

        String differentEmail =
                UUID.randomUUID() + "@example.com";

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(differentEmail, token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REGISTRATION_TOKEN"));

        assertThat(userRepository.existsByEmail(differentEmail))
                .isFalse();

        // Incorrect email must not consume the valid token.

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, token)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectConsumedRegistrationToken() throws Exception {

        String token = issueRegistrationToken(email);

        verificationTokenService.consume(
                email,
                VerificationTokenPurpose.REGISTRATION,
                token
        );

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REGISTRATION_TOKEN"));

        assertThat(userRepository.existsByEmail(email))
                .isFalse();
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        String firstToken = issueRegistrationToken(email);

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, firstToken)))
                .andExpect(status().isCreated());

        String secondToken = issueRegistrationToken(email);

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody(email, secondToken)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("EMAIL_ALREADY_EXISTS"));
    }

    private String issueRegistrationToken(String email) {

        IssuedVerificationToken issuedToken =
                verificationTokenService.issue(
                        email,
                        VerificationTokenPurpose.REGISTRATION
                );

        return issuedToken.token();
    }

    private String registrationBody(
            String email,
            String token
    ) {

        return """
                {
                    "displayName": "Test User",
                    "email": "%s",
                    "password": "%s",
                    "registrationToken": "%s"
                }
                """.formatted(email, PASSWORD, token);
    }
}