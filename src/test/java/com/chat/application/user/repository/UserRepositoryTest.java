package com.chat.application.user.repository;

import com.chat.application.user.entity.User;
import com.chat.application.user.enums.Role;
import com.chat.application.user.enums.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistUserWithDefaultValues(){
        // Arrange
        User user = new User();
        user.setDisplay_name("Aman Mishra");
        user.setEmail("aman@example.com");

        //Act
        User savedUser = userRepository.saveAndFlush(user);

        entityManager.clear();

        User persistedUser = userRepository
                .findByEmail("aman@example.com")
                .orElseThrow();

        // Assert
        assertThat(persistedUser.getId())
                .isNotNull()
                .isEqualTo(savedUser.getId());

        assertThat(persistedUser.getDisplay_name())
                .isEqualTo("Aman Mishra");

        assertThat(persistedUser.getEmail())
                .isEqualTo("aman@example.com");

        assertThat(persistedUser.getRole())
                .isEqualTo(Role.USER);

        assertThat(persistedUser.getStatus())
                .isEqualTo(UserStatus.ACTIVE);

        assertThat(persistedUser.isEmailVerified())
                .isFalse();

        assertThat(persistedUser.getCreatedAt())
                .isNotNull();

        assertThat(persistedUser.getUpdatedAt())
                .isNotNull();
    }

    @Test
    void shouldRejectDuplicateEmail() {
        // Arrange
        User firstUser = new User();
        firstUser.setDisplay_name("Aman Mishra");
        firstUser.setEmail("aman@example.com");

        userRepository.saveAndFlush(firstUser);

        User secondUser = new User();
        secondUser.setDisplay_name("Another User");
        secondUser.setEmail("aman@example.com");

        //Act and Asset
        assertThatThrownBy(()->
                userRepository.saveAndFlush(secondUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
