CREATE TABLE used_refresh_tokens
(
    token_hash VARCHAR(64) PRIMARY KEY,

    session_id UUID        NOT NULL,

    used_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_used_refresh_tokens_session
        FOREIGN KEY (session_id)
            REFERENCES refresh_sessions (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_used_refresh_tokens_session_id
    ON used_refresh_tokens (session_id);