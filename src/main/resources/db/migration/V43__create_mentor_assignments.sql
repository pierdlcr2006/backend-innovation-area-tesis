CREATE TABLE projects.mentor_assignments (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    mentor_id UUID NOT NULL REFERENCES auth.users(id),
    assigned_by UUID NOT NULL REFERENCES auth.users(id),
    status VARCHAR(20) NOT NULL,
    assigned_at TIMESTAMPTZ NOT NULL,
    responded_at TIMESTAMPTZ,
    CONSTRAINT ck_mentor_assignment_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'SUPERSEDED'))
);

CREATE UNIQUE INDEX ux_mentor_assignment_pending_project
    ON projects.mentor_assignments(project_id) WHERE status = 'PENDING';
CREATE INDEX ix_mentor_assignments_mentor ON projects.mentor_assignments(mentor_id, assigned_at DESC);
