package com.chat.application.conversation.entity;

import com.chat.application.user.entity.User;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "direct_conversations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_direct_conversations_user_pair",
                        columnNames = {
                                "user_one_id",
                                "user_two_id"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class DirectConversation {

    @Id
    @Column(name = "conversation_id")
    private UUID conversationId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_one_id", nullable = false)
    private User userOne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_two_id", nullable = false)
    private User userTwo;
}