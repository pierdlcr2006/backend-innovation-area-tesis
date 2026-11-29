CREATE SCHEMA IF NOT EXISTS projects;

CREATE TABLE projects.innovation_lines (
    id UUID PRIMARY KEY,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE projects.projects (
    id UUID PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    executive_summary VARCHAR(1200),
    innovation_line_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    visibility VARCHAR(30) NOT NULL,
    campus_code VARCHAR(40) NOT NULL,
    career_code VARCHAR(40) NOT NULL,
    version INTEGER NOT NULL,
    tags VARCHAR(700),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID NOT NULL,
    updated_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_projects_innovation_line FOREIGN KEY (innovation_line_id) REFERENCES projects.innovation_lines (id),
    CONSTRAINT fk_projects_created_by FOREIGN KEY (created_by) REFERENCES auth.users (id),
    CONSTRAINT fk_projects_updated_by FOREIGN KEY (updated_by) REFERENCES auth.users (id),
    CONSTRAINT ck_projects_version_positive CHECK (version > 0)
);

CREATE TABLE projects.project_members (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    joined_at TIMESTAMPTZ NOT NULL,
    removed_at TIMESTAMPTZ,
    CONSTRAINT fk_project_members_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_members_user FOREIGN KEY (user_id) REFERENCES auth.users (id)
);

CREATE TABLE projects.project_stages (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    start_date DATE,
    end_date DATE,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    order_index INTEGER NOT NULL DEFAULT 0,
    created_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    CONSTRAINT fk_project_stages_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_stages_created_by FOREIGN KEY (created_by) REFERENCES auth.users (id),
    CONSTRAINT ck_project_stages_order_index CHECK (order_index >= 0)
);

CREATE TABLE projects.project_documents (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    file_name VARCHAR(240) NOT NULL,
    file_url VARCHAR(700) NOT NULL,
    content_type VARCHAR(120),
    file_size BIGINT NOT NULL DEFAULT 0,
    document_type VARCHAR(40) NOT NULL,
    uploaded_by UUID NOT NULL,
    uploaded_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_documents_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_documents_uploaded_by FOREIGN KEY (uploaded_by) REFERENCES auth.users (id),
    CONSTRAINT ck_project_documents_file_size CHECK (file_size >= 0)
);

CREATE TABLE projects.project_evaluations (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    reviewer_id UUID NOT NULL,
    score NUMERIC(5, 2) NOT NULL,
    comments VARCHAR(2000),
    evaluated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_evaluations_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_evaluations_reviewer FOREIGN KEY (reviewer_id) REFERENCES auth.users (id),
    CONSTRAINT ck_project_evaluations_score CHECK (score >= 0 AND score <= 100)
);

CREATE TABLE projects.project_comments (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    author_id UUID NOT NULL,
    comment_text VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_comments_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_comments_author FOREIGN KEY (author_id) REFERENCES auth.users (id)
);

CREATE TABLE projects.project_timeline_events (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    type VARCHAR(60) NOT NULL,
    description VARCHAR(700) NOT NULL,
    actor_id UUID NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_timeline_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_timeline_actor FOREIGN KEY (actor_id) REFERENCES auth.users (id)
);

CREATE TABLE projects.project_kpis (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(160) NOT NULL,
    kpi_value VARCHAR(180) NOT NULL,
    measured_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_kpis_project FOREIGN KEY (project_id) REFERENCES projects.projects (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX ux_projects_innovation_lines_code ON projects.innovation_lines (code);
CREATE INDEX ix_projects_innovation_lines_active ON projects.innovation_lines (active);

CREATE INDEX ix_projects_projects_status ON projects.projects (status);
CREATE INDEX ix_projects_projects_campus_career ON projects.projects (campus_code, career_code);
CREATE INDEX ix_projects_projects_innovation_line ON projects.projects (innovation_line_id);
CREATE INDEX ix_projects_projects_created_at ON projects.projects (created_at);
CREATE INDEX ix_projects_projects_deleted ON projects.projects (deleted);
CREATE INDEX ix_projects_projects_name_lower ON projects.projects (LOWER(name));

CREATE INDEX ix_project_members_project ON projects.project_members (project_id);
CREATE INDEX ix_project_members_user ON projects.project_members (user_id);
CREATE INDEX ix_project_members_role ON projects.project_members (role);
CREATE UNIQUE INDEX ux_project_members_active_user ON projects.project_members (project_id, user_id) WHERE active = TRUE;

CREATE INDEX ix_project_stages_project ON projects.project_stages (project_id);
CREATE INDEX ix_project_stages_project_order ON projects.project_stages (project_id, order_index);
CREATE INDEX ix_project_documents_project ON projects.project_documents (project_id);
CREATE INDEX ix_project_evaluations_project ON projects.project_evaluations (project_id);
CREATE INDEX ix_project_comments_project ON projects.project_comments (project_id);
CREATE INDEX ix_project_timeline_project_time ON projects.project_timeline_events (project_id, occurred_at DESC);
CREATE INDEX ix_project_kpis_project ON projects.project_kpis (project_id);
