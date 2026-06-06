ALTER TABLE intelligence.chat_sessions
    ADD COLUMN IF NOT EXISTS project_id UUID;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
          FROM pg_constraint
         WHERE conname = 'fk_intelligence_chat_sessions_project'
           AND conrelid = 'intelligence.chat_sessions'::regclass
    ) THEN
        ALTER TABLE intelligence.chat_sessions
            ADD CONSTRAINT fk_intelligence_chat_sessions_project
            FOREIGN KEY (project_id) REFERENCES projects.projects (id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_intelligence_chat_sessions_user_project
    ON intelligence.chat_sessions (user_id, project_id, updated_at DESC);

CREATE INDEX IF NOT EXISTS ix_intelligence_chat_sessions_project
    ON intelligence.chat_sessions (project_id, updated_at DESC);
