CREATE TABLE auth.users (
    id UUID PRIMARY KEY,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(120),
    full_name VARCHAR(180) NOT NULL,
    provider VARCHAR(30) NOT NULL,
    provider_id VARCHAR(180),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    last_login_at TIMESTAMPTZ
);

CREATE UNIQUE INDEX ux_auth_users_email ON auth.users (email);
CREATE INDEX ix_auth_users_status ON auth.users (status);
