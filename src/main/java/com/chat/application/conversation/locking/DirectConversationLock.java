package com.chat.application.conversation.locking;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DirectConversationLock {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public void acquire(UUID userOneId, UUID userTwoId) {

        String lockKey = "chat:direct:"
                + userOneId
                + ":"
                + userTwoId;

        jdbcTemplate.query(
                """
                        SELECT pg_advisory_xact_lock(
                            hashtextextended(?, 0)
                        )
                        """,
                preparedStatement ->
                        preparedStatement.setString(1, lockKey),
                resultSet -> {
                    // The query only acquires the lock.
                }
        );
    }
}