CREATE TABLE auth.refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    session_id VARCHAR(80) NOT NULL,
    token_hash VARCHAR(128) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    created_by_ip VARCHAR(80),
    user_agent VARCHAR(500),
    CONSTRAINT fk_auth_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES auth.users (id)
);

CREATE UNIQUE INDEX ux_auth_refresh_tokens_token_hash ON auth.refresh_tokens (token_hash);
CREATE INDEX ix_auth_refresh_tokens_user_id ON auth.refresh_tokens (user_id);
CREATE INDEX ix_auth_refresh_tokens_session_id ON auth.refresh_tokens (session_id);
CREATE INDEX ix_auth_refresh_tokens_expires_at ON auth.refresh_tokens (expires_at);
