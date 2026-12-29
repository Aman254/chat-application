CREATE TABLE conversation_members
(

    conversation_id UUID        NOT NULL,

    user_id         UUID        NOT NULL,

    joined_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_conversation_members
        PRIMARY KEY (conversation_id, user_id),

    CONSTRAINT fk_conversation_members_conversation
        FOREIGN KEY (conversation_id)
            REFERENCES conversations (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_conversation_members_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)

);

CREATE INDEX idx_conversation_members_user_id
    ON conversation_members (user_id);