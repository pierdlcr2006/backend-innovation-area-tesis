CREATE TABLE projects.project_messages (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    author_id UUID NOT NULL REFERENCES auth.users(id),
    body VARCHAR(4000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_project_message_body CHECK (LENGTH(BTRIM(body)) BETWEEN 1 AND 4000)
);

CREATE INDEX ix_project_messages_poll ON projects.project_messages(project_id, created_at, id);

CREATE TABLE projects.project_message_attachments (
    id UUID PRIMARY KEY,
    message_id UUID NOT NULL REFERENCES projects.project_messages(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(160) NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size BETWEEN 1 AND 26214400),
    storage_key VARCHAR(800) NOT NULL UNIQUE
);

CREATE INDEX ix_project_message_attachments_message ON projects.project_message_attachments(message_id);
