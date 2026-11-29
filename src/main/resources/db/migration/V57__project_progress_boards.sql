CREATE TABLE projects.project_progress_boards (
    project_id UUID PRIMARY KEY REFERENCES projects.projects(id) ON DELETE CASCADE,
    revision INTEGER NOT NULL,
    boards JSONB NOT NULL CHECK (jsonb_typeof(boards) = 'array')
);

CREATE TABLE projects.project_progress_activity (
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    revision INTEGER NOT NULL,
    actor_id UUID NOT NULL REFERENCES auth.users(id),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    task_ids TEXT[] NOT NULL,
    PRIMARY KEY (project_id, revision)
);
