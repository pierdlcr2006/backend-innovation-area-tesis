CREATE TABLE applications.project_conversions (
    application_id UUID PRIMARY KEY REFERENCES applications.project_applications(id),
    project_id UUID NOT NULL UNIQUE REFERENCES projects.projects(id),
    converted_by UUID NOT NULL REFERENCES auth.users(id),
    converted_at TIMESTAMPTZ NOT NULL
);
