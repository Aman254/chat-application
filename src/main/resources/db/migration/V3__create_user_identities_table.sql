CREATE TABLE user_identities (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                 user_id UUID NOT NULL,

                                 provider VARCHAR(30) NOT NULL,

                                 provider_subject VARCHAR(255) NOT NULL,

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                 updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                 CONSTRAINT fk_user_identities_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES users (id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT uq_user_identities_provider_subject
                                     UNIQUE (provider, provider_subject)
);

CREATE INDEX idx_user_identities_user_id
    ON user_identities (user_id);