package com.chat.application.message.repository;

import com.chat.application.message.entity.Message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MessageRepository
        extends JpaRepository<Message, UUID> {

    @Query(value = """
            SELECT m.*
            FROM messages m
            WHERE m.conversation_id = :conversationId
            ORDER BY m.created_at DESC, m.id DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Message> findLatestMessages(

            @Param("conversationId")
            UUID conversationId,

            @Param("limit")
            int limit
    );

    @Query(value = """
            SELECT m.*
            FROM messages m
            WHERE m.conversation_id = :conversationId
              AND (m.created_at, m.id)
                  < (:cursorCreatedAt, :cursorMessageId)
            ORDER BY m.created_at DESC, m.id DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Message> findOlderMessages(

            @Param("conversationId")
            UUID conversationId,

            @Param("cursorCreatedAt")
            Instant cursorCreatedAt,

            @Param("cursorMessageId")
            UUID cursorMessageId,

            @Param("limit")
            int limit
    );

    @Query(value = """
            SELECT DISTINCT ON (m.conversation_id) m.*
            FROM messages m
            WHERE m.conversation_id IN (:conversationIds)
            ORDER BY
                m.conversation_id,
                m.created_at DESC,
                m.id DESC
            """, nativeQuery = true)
    List<Message> findLatestMessagesByConversationIds(

            @Param("conversationIds")
            List<UUID> conversationIds
    );
}