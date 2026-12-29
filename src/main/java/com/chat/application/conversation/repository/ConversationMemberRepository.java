package com.chat.application.conversation.repository;

import com.chat.application.conversation.entity.ConversationMember;
import com.chat.application.conversation.entity.ConversationMemberId;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationMemberRepository
        extends JpaRepository<ConversationMember, ConversationMemberId> {

    boolean existsByIdConversationIdAndIdUserId(
            UUID conversationId,
            UUID userId
    );

    List<ConversationMember> findAllByIdConversationId(
            UUID conversationId
    );

    List<ConversationMember> findAllByIdUserId(
            UUID userId
    );
}