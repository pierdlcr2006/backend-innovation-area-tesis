CREATE TABLE IF NOT EXISTS auth.password_reset_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    requested_ip VARCHAR(80),
    user_agent VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_password_reset_tokens_token_hash
    ON auth.password_reset_tokens(token_hash);

CREATE INDEX IF NOT EXISTS ix_password_reset_tokens_user_id
    ON auth.password_reset_tokens(user_id);

CREATE INDEX IF NOT EXISTS ix_password_reset_tokens_expires_at
    ON auth.password_reset_tokens(expires_at);
