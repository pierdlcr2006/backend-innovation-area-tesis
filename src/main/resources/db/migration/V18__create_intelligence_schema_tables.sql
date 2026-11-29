CREATE SCHEMA IF NOT EXISTS intelligence;

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE intelligence.chat_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    project_id UUID,
    title VARCHAR(180) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_intelligence_chat_sessions_user FOREIGN KEY (user_id) REFERENCES auth.users (id),
    CONSTRAINT fk_intelligence_chat_sessions_project FOREIGN KEY (project_id) REFERENCES projects.projects (id)
);

CREATE TABLE intelligence.chat_messages (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_intelligence_chat_messages_session FOREIGN KEY (session_id) REFERENCES intelligence.chat_sessions (id) ON DELETE CASCADE
);

CREATE TABLE intelligence.project_knowledge_chunks (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    project_name VARCHAR(180) NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    source_id UUID,
    source_name VARCHAR(240) NOT NULL,
    content TEXT NOT NULL,
    embedding VECTOR(1536) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    submitted_by UUID,
    submitted_by_name VARCHAR(180),
    submitted_at TIMESTAMPTZ,
    uploaded_by UUID,
    uploaded_by_name VARCHAR(180),
    uploaded_at TIMESTAMPTZ,
    project_owner_id UUID,
    project_status VARCHAR(30),
    campus_code VARCHAR(40),
    innovation_line_code VARCHAR(80),
    content_hash VARCHAR(64) NOT NULL,
    chunk_index INTEGER NOT NULL,
    page_number INTEGER,
    embedding_model VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    indexed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_intelligence_chunks_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_intelligence_chunks_submitted_by FOREIGN KEY (submitted_by) REFERENCES auth.users (id),
    CONSTRAINT fk_intelligence_chunks_uploaded_by FOREIGN KEY (uploaded_by) REFERENCES auth.users (id),
    CONSTRAINT ck_intelligence_chunks_index CHECK (chunk_index >= 0)
);

CREATE TABLE intelligence.chat_retrieval_sources (
    id UUID PRIMARY KEY,
    message_id UUID NOT NULL,
    chunk_id UUID NOT NULL,
    project_id UUID NOT NULL,
    project_name VARCHAR(180) NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    source_id UUID,
    source_name VARCHAR(240) NOT NULL,
    submitted_by UUID,
    submitted_by_name VARCHAR(180),
    submitted_at TIMESTAMPTZ,
    page_number INTEGER,
    chunk_index INTEGER NOT NULL,
    score NUMERIC(8, 6) NOT NULL,
    snippet VARCHAR(700) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_intelligence_chat_sources_message FOREIGN KEY (message_id) REFERENCES intelligence.chat_messages (id) ON DELETE CASCADE,
    CONSTRAINT fk_intelligence_chat_sources_chunk FOREIGN KEY (chunk_id) REFERENCES intelligence.project_knowledge_chunks (id),
    CONSTRAINT fk_intelligence_chat_sources_project FOREIGN KEY (project_id) REFERENCES projects.projects (id)
);

CREATE INDEX ix_intelligence_chat_sessions_user ON intelligence.chat_sessions (user_id, updated_at DESC);
CREATE INDEX ix_intelligence_chat_sessions_user_project ON intelligence.chat_sessions (user_id, project_id, updated_at DESC);
CREATE INDEX ix_intelligence_chat_sessions_project ON intelligence.chat_sessions (project_id, updated_at DESC);
CREATE INDEX ix_intelligence_chat_messages_session ON intelligence.chat_messages (session_id, created_at ASC);
CREATE INDEX ix_intelligence_chunks_project ON intelligence.project_knowledge_chunks (project_id);
CREATE INDEX ix_intelligence_chunks_active_project ON intelligence.project_knowledge_chunks (active, project_id);
CREATE INDEX ix_intelligence_chunks_campus ON intelligence.project_knowledge_chunks (campus_code);
CREATE INDEX ix_intelligence_chunks_source ON intelligence.project_knowledge_chunks (source_type, source_id);
CREATE INDEX ix_intelligence_chunks_metadata_gin ON intelligence.project_knowledge_chunks USING GIN (metadata);
CREATE INDEX ix_intelligence_chunks_embedding_cosine ON intelligence.project_knowledge_chunks USING HNSW (embedding vector_cosine_ops);
CREATE INDEX ix_intelligence_chat_sources_message ON intelligence.chat_retrieval_sources (message_id);

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000080', 'AI_PROJECT_CHAT', 'INTELLIGENCE', 'Use project intelligence RAG chat', TRUE),
('20000000-0000-0000-0000-000000000081', 'AI_KNOWLEDGE_READ', 'INTELLIGENCE', 'Read project knowledge chunks and sources', TRUE),
('20000000-0000-0000-0000-000000000082', 'AI_KNOWLEDGE_INDEX', 'INTELLIGENCE', 'Reindex project knowledge for RAG retrieval', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'INTELLIGENCE'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN ('AI_PROJECT_CHAT', 'AI_KNOWLEDGE_READ', 'AI_KNOWLEDGE_INDEX')
WHERE r.code = 'INNOVATION_COORDINATOR'
ON CONFLICT (role_id, permission_id) DO NOTHING;
