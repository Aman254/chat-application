package com.chat.application.conversation.repository;

import com.chat.application.conversation.entity.DirectConversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DirectConversationRepository
        extends JpaRepository<DirectConversation, UUID> {

    Optional<DirectConversation> findByUserOne_IdAndUserTwo_Id(
            UUID userOneId,
            UUID userTwoId
    );

    @Query("""
            SELECT dc
            FROM DirectConversation dc
            JOIN FETCH dc.conversation c
            JOIN FETCH dc.userOne u1
            JOIN FETCH dc.userTwo u2
            WHERE u1.id = :userId
               OR u2.id = :userId
            ORDER BY c.updatedAt DESC, c.id DESC
            """)
    List<DirectConversation> findAllByParticipantId(
            @Param("userId") UUID userId
    );
}