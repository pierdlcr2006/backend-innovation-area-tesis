CREATE TABLE projects.certificates (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id),
    code VARCHAR(64) NOT NULL UNIQUE CHECK (code ~ '^[A-Za-z0-9_-]+$'),
    title VARCHAR(200) NOT NULL,
    recipient_name VARCHAR(180) NOT NULL,
    description VARCHAR(500) NOT NULL,
    issued_on DATE NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    image_key VARCHAR(32)
);
CREATE INDEX idx_certificates_recipient ON projects.certificates(user_id, issued_on DESC, id);
