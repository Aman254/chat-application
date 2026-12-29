package com.chat.application.conversation.repository;

import com.chat.application.conversation.entity.DirectConversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DirectConversationRepository
        extends JpaRepository<DirectConversation, UUID> {

    Optional<DirectConversation> findByUserOne_IdAndUserTwo_Id(
            UUID userOneId,
            UUID userTwoId
    );
}