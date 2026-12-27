CREATE TABLE user_credentials(
    user_id UUID PRIMARY KEY,

    password_hash TEXT NOT NULL,

    password_changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_users_credentials_user
                             FOREIGN KEY (user_id)
                             REFERENCES users(id)
                             ON DELETE CASCADE
);