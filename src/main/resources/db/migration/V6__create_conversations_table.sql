CREATE TABLE conversations
(

    id         UUID PRIMARY KEY     DEFAULT gen_random_uuid(),

    type       VARCHAR(20) NOT NULL DEFAULT 'DIRECT',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_conversations_type
        CHECK (type IN ('DIRECT', 'GROUP'))

);