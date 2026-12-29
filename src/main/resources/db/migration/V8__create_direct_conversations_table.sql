CREATE TABLE direct_conversations
(

    conversation_id UUID PRIMARY KEY,

    user_one_id     UUID NOT NULL,

    user_two_id     UUID NOT NULL,

    CONSTRAINT fk_direct_conversations_conversation
        FOREIGN KEY (conversation_id)
            REFERENCES conversations (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_direct_conversations_user_one
        FOREIGN KEY (conversation_id, user_one_id)
            REFERENCES conversation_members (conversation_id, user_id),

    CONSTRAINT fk_direct_conversations_user_two
        FOREIGN KEY (conversation_id, user_two_id)
            REFERENCES conversation_members (conversation_id, user_id),

    CONSTRAINT uq_direct_conversations_user_pair
        UNIQUE (user_one_id, user_two_id),

    CONSTRAINT chk_direct_conversations_user_order
        CHECK (user_one_id < user_two_id)

);