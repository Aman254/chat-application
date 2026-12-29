package com.chat.application.config.dev;

import com.chat.application.user.entity.User;
import com.chat.application.user.entity.UserCredential;
import com.chat.application.user.repository.UserRepository;
import com.chat.application.user.repository.UserCredentialRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Profile("local-seed")
@RequiredArgsConstructor
public class DevUserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {

        createUser(
                "Rahul Sharma",
                "rahul@example.com"
        );

        createUser(
                "Priya Singh",
                "priya@example.com"
        );

        createUser(
                "Rohan Verma",
                "rohan@example.com"
        );
    }

    private void createUser(
            String displayName,
            String email
    ) {

        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = new User();

        user.setDisplay_name(displayName);
        user.setEmail(email);
        user.setEmailVerified(true);
        user.setBio("Hey there! I'm using Chatlify.");

        User savedUser = userRepository.saveAndFlush(user);

        UserCredential credential = new UserCredential();

        credential.setUser(savedUser);

        credential.setPasswordHash(
                passwordEncoder.encode("ChatlifyLocal@12345")
        );

        userCredentialRepository.save(credential);

        log.info("Created local development user: {}", email);
    }
}