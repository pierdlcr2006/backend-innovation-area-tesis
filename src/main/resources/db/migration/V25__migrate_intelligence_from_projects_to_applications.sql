DROP TABLE IF EXISTS intelligence.chat_retrieval_sources;
DROP TABLE IF EXISTS intelligence.project_knowledge_chunks;

ALTER TABLE intelligence.chat_sessions
    DROP CONSTRAINT IF EXISTS fk_intelligence_chat_sessions_project;

DROP INDEX IF EXISTS intelligence.ix_intelligence_chat_sessions_user_project;
DROP INDEX IF EXISTS intelligence.ix_intelligence_chat_sessions_project;

ALTER TABLE intelligence.chat_sessions
    DROP COLUMN IF EXISTS project_id,
    ADD COLUMN IF NOT EXISTS application_id UUID;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
          FROM pg_constraint
         WHERE conname = 'fk_intelligence_chat_sessions_application'
           AND conrelid = 'intelligence.chat_sessions'::regclass
    ) THEN
        ALTER TABLE intelligence.chat_sessions
            ADD CONSTRAINT fk_intelligence_chat_sessions_application
            FOREIGN KEY (application_id) REFERENCES applications.project_applications (id);
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS intelligence.application_knowledge_chunks (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL,
    application_title VARCHAR(180) NOT NULL,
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
    applicant_user_id UUID,
    application_status VARCHAR(40),
    campus_code VARCHAR(40),
    innovation_line_code VARCHAR(80),
    content_hash VARCHAR(64) NOT NULL,
    chunk_index INTEGER NOT NULL,
    page_number INTEGER,
    embedding_model VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    indexed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_intelligence_chunks_application FOREIGN KEY (application_id) REFERENCES applications.project_applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_intelligence_chunks_submitted_by FOREIGN KEY (submitted_by) REFERENCES auth.users (id),
    CONSTRAINT fk_intelligence_chunks_uploaded_by FOREIGN KEY (uploaded_by) REFERENCES auth.users (id),
    CONSTRAINT fk_intelligence_chunks_applicant FOREIGN KEY (applicant_user_id) REFERENCES auth.users (id),
    CONSTRAINT ck_intelligence_application_chunks_index CHECK (chunk_index >= 0)
);

CREATE TABLE intelligence.chat_retrieval_sources (
    id UUID PRIMARY KEY,
    message_id UUID NOT NULL,
    chunk_id UUID NOT NULL,
    application_id UUID NOT NULL,
    application_title VARCHAR(180) NOT NULL,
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
    CONSTRAINT fk_intelligence_chat_sources_chunk FOREIGN KEY (chunk_id) REFERENCES intelligence.application_knowledge_chunks (id),
    CONSTRAINT fk_intelligence_chat_sources_application FOREIGN KEY (application_id) REFERENCES applications.project_applications (id)
);

CREATE INDEX IF NOT EXISTS ix_intelligence_chat_sessions_user_application
    ON intelligence.chat_sessions (user_id, application_id, updated_at DESC);

CREATE INDEX IF NOT EXISTS ix_intelligence_chat_sessions_application
    ON intelligence.chat_sessions (application_id, updated_at DESC);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_application
    ON intelligence.application_knowledge_chunks (application_id);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_active_application
    ON intelligence.application_knowledge_chunks (active, application_id);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_campus
    ON intelligence.application_knowledge_chunks (campus_code);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_source
    ON intelligence.application_knowledge_chunks (source_type, source_id);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_metadata_gin
    ON intelligence.application_knowledge_chunks USING GIN (metadata);

CREATE INDEX IF NOT EXISTS ix_intelligence_chunks_embedding_cosine
    ON intelligence.application_knowledge_chunks USING HNSW (embedding vector_cosine_ops);

CREATE INDEX IF NOT EXISTS ix_intelligence_chat_sources_message
    ON intelligence.chat_retrieval_sources (message_id);

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000083', 'AI_APPLICATION_CHAT', 'INTELLIGENCE', 'Use application intelligence RAG chat', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

UPDATE auth.permissions
   SET active = FALSE,
       description = 'Deprecated project-scoped AI chat permission'
 WHERE code = 'AI_PROJECT_CHAT';

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN ('AI_APPLICATION_CHAT', 'AI_KNOWLEDGE_READ', 'AI_KNOWLEDGE_INDEX')
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN', 'INNOVATION_COORDINATOR')
ON CONFLICT (role_id, permission_id) DO NOTHING;
