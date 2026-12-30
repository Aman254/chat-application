package com.chat.application.message.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;
import com.chat.application.conversation.entity.Conversation;
import com.chat.application.conversation.repository.ConversationMemberRepository;
import com.chat.application.conversation.repository.ConversationRepository;
import com.chat.application.conversation.service.ConversationAccessService;

import com.chat.application.message.dto.request.SendMessageRequest;
import com.chat.application.message.dto.response.MessagePageResponse;
import com.chat.application.message.dto.response.MessageResponse;
import com.chat.application.message.entity.Message;
import com.chat.application.message.event.MessageCreatedEvent;
import com.chat.application.message.pagination.MessageCursor;
import com.chat.application.message.pagination.MessageCursorCodec;
import com.chat.application.message.repository.MessageRepository;

import com.chat.application.user.entity.User;
import com.chat.application.user.service.UserAccessService;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    private final ConversationRepository conversationRepository;

    private final ConversationAccessService
            conversationAccessService;

    private final UserAccessService userAccessService;

    private final MessageCursorCodec messageCursorCodec;

    private static final int MAX_PAGE_SIZE = 100;

    private final ApplicationEventPublisher eventPublisher;

    private final ConversationMemberRepository conversationMemberRepository;

    @Transactional
    public MessageResponse sendMessage(
            UUID currentUserId,
            UUID conversationId,
            SendMessageRequest request
    ) {

        User sender =
                userAccessService.requireActiveUser(currentUserId);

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

        MessageResponse response = toResponse(savedMessage);

        List<UUID> participantIds =
                conversationMemberRepository
                        .findAllByIdConversationId(conversationId)
                        .stream()
                        .map(member -> member.getId().getUserId())
                        .toList();

        eventPublisher.publishEvent(
                new MessageCreatedEvent(
                        response,
                        participantIds
                )
        );

        return response;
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

    @Transactional(readOnly = true)
    public MessagePageResponse getMessages(
            UUID currentUserId,
            UUID conversationId,
            int limit,
            String cursor
    ) {

        userAccessService.requireActiveUser(
                currentUserId
        );

        conversationAccessService.requireMembership(
                conversationId,
                currentUserId
        );

        if (limit < 1 || limit > MAX_PAGE_SIZE) {

            throw new ApiException(
                    ErrorCode.INVALID_PAGE_SIZE
            );
        }

        int fetchLimit = limit + 1;

        List<Message> messages;

        if (cursor == null) {

            messages =
                    messageRepository.findLatestMessages(
                            conversationId,
                            fetchLimit
                    );

        } else {

            MessageCursor decodedCursor =
                    messageCursorCodec.decode(cursor);

            messages =
                    messageRepository.findOlderMessages(
                            conversationId,
                            decodedCursor.createdAt(),
                            decodedCursor.messageId(),
                            fetchLimit
                    );
        }

        boolean hasMore = messages.size() > limit;

        List<Message> pageMessages = hasMore
                ? messages.subList(0, limit)
                : messages;

        String nextCursor = null;

        if (hasMore) {

            Message oldestMessage =
                    pageMessages.getLast();

            nextCursor = messageCursorCodec.encode(
                    new MessageCursor(
                            oldestMessage.getCreatedAt(),
                            oldestMessage.getId()
                    )
            );
        }

        List<MessageResponse> responses =
                new ArrayList<>(
                        pageMessages.stream()
                                .map(this::toResponse)
                                .toList()
                );

        Collections.reverse(responses);

        return new MessagePageResponse(
                responses,
                nextCursor,
                hasMore
        );
    }
}