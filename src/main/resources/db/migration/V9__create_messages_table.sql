CREATE TABLE messages
(

    id              UUID PRIMARY KEY     DEFAULT gen_random_uuid(),

    conversation_id UUID        NOT NULL,

    sender_id       UUID        NOT NULL,

    content         TEXT        NOT NULL,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_messages_conversation
        FOREIGN KEY (conversation_id)
            REFERENCES conversations (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_messages_sender_membership
        FOREIGN KEY (conversation_id, sender_id)
            REFERENCES conversation_members (conversation_id, user_id),

    CONSTRAINT chk_messages_content
        CHECK (
            CHAR_LENGTH(TRIM(content)) > 0
                AND CHAR_LENGTH(content) <= 4000
            )

);

CREATE INDEX idx_messages_conversation_history
    ON messages (conversation_id, created_at DESC, id DESC);