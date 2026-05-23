CREATE INDEX ix_auth_users_provider ON auth.users (provider);
CREATE INDEX ix_auth_users_provider_id ON auth.users (provider_id);
CREATE INDEX ix_auth_refresh_tokens_active ON auth.refresh_tokens (revoked_at, expires_at);
