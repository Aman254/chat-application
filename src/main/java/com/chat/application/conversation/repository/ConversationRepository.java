package com.chat.application.conversation.repository;

import com.chat.application.conversation.entity.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface ConversationRepository
        extends JpaRepository<Conversation, UUID> {

    @Modifying
    @Query("""
            UPDATE Conversation c
            SET c.updatedAt = :updatedAt
            WHERE c.id = :conversationId
              AND c.updatedAt < :updatedAt
            """)
    int updateActivity(
            @Param("conversationId") UUID conversationId,
            @Param("updatedAt") Instant updatedAt
    );
}