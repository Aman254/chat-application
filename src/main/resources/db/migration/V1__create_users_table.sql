CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                       display_name VARCHAR(100) NOT NULL,
                       email VARCHAR(254) NOT NULL,

                       email_verified BOOLEAN NOT NULL DEFAULT FALSE,

                       avatar_url TEXT,
                       bio VARCHAR(250),

                       role VARCHAR(20) NOT NULL DEFAULT 'USER',
                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                       last_login_at TIMESTAMPTZ,

                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                       CONSTRAINT uq_users_email
                           UNIQUE (email),

                       CONSTRAINT chk_users_email_normalized
                           CHECK (
                               email = LOWER(TRIM(email))
                                   AND email <> ''
                               ),

                       CONSTRAINT chk_users_display_name
                           CHECK (TRIM(display_name) <> ''),

                       CONSTRAINT chk_users_role
                           CHECK (role IN ('USER', 'ADMIN')),

                       CONSTRAINT chk_users_status
                           CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);