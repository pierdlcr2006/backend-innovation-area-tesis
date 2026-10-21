CREATE TABLE projects.mentor_sessions (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    mentor_id UUID NOT NULL REFERENCES auth.users(id),
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    duration_minutes INTEGER NOT NULL,
    modality VARCHAR(20) NOT NULL,
    meeting_url VARCHAR(700),
    agenda VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL,
    minutes_text VARCHAR(4000),
    agreements VARCHAR(4000),
    minutes_document_id UUID REFERENCES projects.project_documents(id) DEFERRABLE INITIALLY DEFERRED,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_mentor_session_duration CHECK (duration_minutes BETWEEN 15 AND 240),
    CONSTRAINT ck_mentor_session_range CHECK (ends_at > starts_at),
    CONSTRAINT ck_mentor_session_modality CHECK (modality IN ('ONLINE', 'IN_PERSON', 'HYBRID')),
    CONSTRAINT ck_mentor_session_status CHECK (status IN ('SCHEDULED', 'DONE', 'CANCELLED'))
);

CREATE TABLE projects.mentor_session_attendees (
    session_id UUID NOT NULL REFERENCES projects.mentor_sessions(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id),
    PRIMARY KEY (session_id, user_id)
);

CREATE INDEX ix_mentor_sessions_project_start ON projects.mentor_sessions(project_id, starts_at);
CREATE INDEX ix_mentor_sessions_mentor_start ON projects.mentor_sessions(mentor_id, starts_at) WHERE status = 'SCHEDULED';
