package com.chat.application.conversation.service;

import com.chat.application.common.exception.ApiException;
import com.chat.application.common.exception.ErrorCode;

import com.chat.application.conversation.dto.request.CreateDirectConversationRequest;
import com.chat.application.conversation.dto.response.ConversationParticipantResponse;
import com.chat.application.conversation.dto.response.ConversationResponse;
import com.chat.application.conversation.dto.response.LastMessageResponse;

import com.chat.application.conversation.entity.Conversation;
import com.chat.application.conversation.entity.ConversationMember;
import com.chat.application.conversation.entity.ConversationMemberId;
import com.chat.application.conversation.entity.DirectConversation;

import com.chat.application.conversation.enums.ConversationType;
import com.chat.application.conversation.locking.DirectConversationLock;
import com.chat.application.conversation.repository.ConversationRepository;
import com.chat.application.conversation.repository.DirectConversationRepository;

import com.chat.application.message.entity.Message;
import com.chat.application.message.repository.MessageRepository;

import com.chat.application.user.entity.User;
import com.chat.application.user.enums.UserStatus;
import com.chat.application.user.repository.UserRepository;
import com.chat.application.user.service.UserAccessService;

import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    private final DirectConversationRepository directConversationRepository;

    private final UserRepository userRepository;

    private final MessageRepository messageRepository;

    private final DirectConversationLock directConversationLock;

    private final EntityManager entityManager;

    private final UserAccessService userAccessService;

    @Transactional
    public ConversationResponse createDirectConversation(
            UUID currentUserId,
            CreateDirectConversationRequest request
    ) {

        UUID recipientId = request.recipientId();

        User currentUser =
                userAccessService.requireActiveUser(currentUserId);

        if (currentUserId.equals(recipientId)) {
            throw new ApiException(
                    ErrorCode.SELF_CONVERSATION_NOT_ALLOWED
            );
        }

        User recipient = requireRecipient(recipientId);

        boolean currentUserFirst = currentUserId.toString()
                .compareTo(recipientId.toString()) < 0;

        User userOne = currentUserFirst
                ? currentUser
                : recipient;

        User userTwo = currentUserFirst
                ? recipient
                : currentUser;

        directConversationLock.acquire(
                userOne.getId(),
                userTwo.getId()
        );

        Optional<DirectConversation> existingConversation =
                directConversationRepository
                        .findByUserOne_IdAndUserTwo_Id(
                                userOne.getId(),
                                userTwo.getId()
                        );

        if (existingConversation.isPresent()) {

            Conversation conversation =
                    existingConversation.get().getConversation();

            Message lastMessage =
                    messageRepository.findLatestMessages(
                                    conversation.getId(),
                                    1
                            )
                            .stream()
                            .findFirst()
                            .orElse(null);

            return toResponse(
                    conversation,
                    recipient,
                    lastMessage
            );
        }

        Conversation conversation = new Conversation();

        conversation.setType(ConversationType.DIRECT);

        Conversation savedConversation =
                conversationRepository.saveAndFlush(conversation);

        createMembership(savedConversation, userOne);

        createMembership(savedConversation, userTwo);

        entityManager.flush();

        DirectConversation directConversation =
                new DirectConversation();

        directConversation.setConversation(savedConversation);

        directConversation.setUserOne(userOne);

        directConversation.setUserTwo(userTwo);

        entityManager.persist(directConversation);

        entityManager.flush();

        return toResponse(savedConversation, recipient);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(
            UUID currentUserId
    ) {

        userAccessService.requireActiveUser(currentUserId);

        List<DirectConversation> directConversations =
                directConversationRepository
                        .findAllByParticipantId(currentUserId);

        if (directConversations.isEmpty()) {
            return List.of();
        }

        List<UUID> conversationIds =
                directConversations.stream()
                        .map(dc -> dc.getConversation().getId())
                        .toList();

        Map<UUID, Message> latestMessages =
                messageRepository
                        .findLatestMessagesByConversationIds(
                                conversationIds
                        )
                        .stream()
                        .collect(Collectors.toMap(
                                message ->
                                        message.getConversation().getId(),
                                Function.identity()
                        ));

        return directConversations.stream()
                .map(directConversation -> {

                    User participant =
                            directConversation.getUserOne()
                                    .getId()
                                    .equals(currentUserId)

                                    ? directConversation.getUserTwo()

                                    : directConversation.getUserOne();

                    Conversation conversation =
                            directConversation.getConversation();

                    Message lastMessage =
                            latestMessages.get(conversation.getId());

                    return toResponse(
                            conversation,
                            participant,
                            lastMessage
                    );

                })
                .toList();
    }

    private void createMembership(
            Conversation conversation,
            User user
    ) {

        ConversationMember member =
                new ConversationMember();

        member.setId(
                new ConversationMemberId(
                        conversation.getId(),
                        user.getId()
                )
        );

        member.setConversation(conversation);

        member.setUser(user);

        entityManager.persist(member);
    }

    private User requireRecipient(UUID recipientId) {

        return userRepository.findById(recipientId)
                .filter(user ->
                        user.getStatus() == UserStatus.ACTIVE
                )
                .filter(User::isEmailVerified)
                .orElseThrow(() ->
                        new ApiException(
                                ErrorCode.RECIPIENT_NOT_FOUND
                        )
                );
    }

    private ConversationResponse toResponse(
            Conversation conversation,
            User participant
    ) {

        return toResponse(
                conversation,
                participant,
                null
        );
    }

    private ConversationResponse toResponse(
            Conversation conversation,
            User participant,
            Message lastMessage
    ) {

        ConversationParticipantResponse participantResponse =
                new ConversationParticipantResponse(
                        participant.getId(),
                        participant.getDisplay_name(),
                        participant.getAvatarUrl()
                );

        LastMessageResponse lastMessageResponse =
                lastMessage == null

                        ? null

                        : new LastMessageResponse(
                        lastMessage.getId(),
                        lastMessage.getSender().getId(),
                        lastMessage.getContent(),
                        lastMessage.getCreatedAt()
                );

        return new ConversationResponse(
                conversation.getId(),
                conversation.getType(),
                participantResponse,
                lastMessageResponse,
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}