package com.chat.application.message.service;

import com.chat.application.conversation.entity.Conversation;
import com.chat.application.conversation.repository.ConversationRepository;
import com.chat.application.conversation.service.ConversationAccessService;

import com.chat.application.message.dto.request.SendMessageRequest;
import com.chat.application.message.dto.response.MessageResponse;
import com.chat.application.message.entity.Message;
import com.chat.application.message.repository.MessageRepository;

import com.chat.application.user.entity.User;
import com.chat.application.user.service.UserAccessService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    private final ConversationRepository conversationRepository;

    private final ConversationAccessService
            conversationAccessService;

    private final UserAccessService userAccessService;

    @Transactional
    public MessageResponse sendMessage(
            UUID currentUserId,
            UUID conversationId,
            SendMessageRequest request
    ) {

        User sender =
                userAccessService.requireActiveUser(
                        currentUserId
                );

        Conversation conversation =
                conversationAccessService.requireMembership(
                        conversationId,
                        currentUserId
                );

        Message message = new Message();

        message.setConversation(conversation);

        message.setSender(sender);

        message.setContent(request.content().strip());

        Message savedMessage =
                messageRepository.saveAndFlush(message);

        conversationRepository.updateActivity(
                conversationId,
                savedMessage.getCreatedAt()
        );

        return toResponse(savedMessage);
    }

    private MessageResponse toResponse(Message message) {

        return new MessageResponse(
                message.getId(),
                message.getConversation().getId(),
                message.getSender().getId(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}