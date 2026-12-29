package com.chat.application.conversation.repository;

import com.chat.application.conversation.entity.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ConversationRepository
        extends JpaRepository<Conversation, UUID> {
}