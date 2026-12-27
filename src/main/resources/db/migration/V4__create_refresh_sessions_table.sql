CREATE TABLE refresh_sessions (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                  user_id UUID NOT NULL,

                                  token_hash VARCHAR(64) NOT NULL,

                                  expires_at TIMESTAMPTZ NOT NULL,

                                  revoked_at TIMESTAMPTZ,

                                  last_used_at TIMESTAMPTZ,

                                  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                  CONSTRAINT fk_refresh_sessions_user
                                      FOREIGN KEY (user_id)
                                          REFERENCES users (id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT uq_refresh_sessions_token_hash
                                      UNIQUE (token_hash),

                                  CONSTRAINT chk_refresh_sessions_expiry
                                      CHECK (expires_at > created_at)
);

CREATE INDEX idx_refresh_sessions_user_id
    ON refresh_sessions (user_id);

CREATE INDEX idx_refresh_sessions_expires_at
    ON refresh_sessions (expires_at);