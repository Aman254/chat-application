package com.chat.application.conversation.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;

import com.chat.application.conversation.entity.Conversation;
import com.chat.application.conversation.repository.ConversationMemberRepository;
import com.chat.application.conversation.repository.ConversationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationAccessService {

    private final ConversationRepository conversationRepository;

    private final ConversationMemberRepository
            conversationMemberRepository;

    public Conversation requireMembership(
            UUID conversationId,
            UUID userId
    ) {

        boolean isMember =
                conversationMemberRepository
                        .existsByIdConversationIdAndIdUserId(
                                conversationId,
                                userId
                        );

        if (!isMember) {
            throw new ApiException(
                    ErrorCode.CONVERSATION_NOT_FOUND
            );
        }

        return conversationRepository.findById(conversationId)
                .orElseThrow(() ->
                        new ApiException(
                                ErrorCode.CONVERSATION_NOT_FOUND
                        )
                );
    }
}