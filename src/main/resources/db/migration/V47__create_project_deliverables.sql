CREATE TABLE projects.rubrics (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE projects.rubric_criteria (
    id UUID PRIMARY KEY,
    rubric_id UUID NOT NULL REFERENCES projects.rubrics(id) ON DELETE CASCADE,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    weight_percent INTEGER NOT NULL CHECK (weight_percent BETWEEN 1 AND 100),
    max_score NUMERIC(5,2) NOT NULL CHECK (max_score > 0),
    order_index INTEGER NOT NULL,
    UNIQUE (rubric_id, order_index)
);

INSERT INTO projects.rubrics (id, name, description) VALUES
('60000000-0000-0000-0000-000000000001', 'Rúbrica general de entregables',
 'Evalúa el cumplimiento, la calidad técnica y la claridad de la evidencia presentada.');

INSERT INTO projects.rubric_criteria (id, rubric_id, name, description, weight_percent, max_score, order_index) VALUES
('60000000-0000-0000-0000-000000000011', '60000000-0000-0000-0000-000000000001',
 'Cumplimiento del hito', 'Grado en que la entrega satisface el objetivo del hito.', 40, 10, 0),
('60000000-0000-0000-0000-000000000012', '60000000-0000-0000-0000-000000000001',
 'Calidad técnica', 'Solidez, coherencia y viabilidad de la solución presentada.', 35, 10, 1),
('60000000-0000-0000-0000-000000000013', '60000000-0000-0000-0000-000000000001',
 'Claridad de la evidencia', 'Orden, legibilidad y respaldo de la documentación.', 25, 10, 2);

CREATE TABLE projects.deliverables (
    id UUID PRIMARY KEY REFERENCES projects.project_stages(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    document_id UUID REFERENCES projects.project_documents(id) ON DELETE RESTRICT,
    status VARCHAR(24) NOT NULL CHECK (status IN ('PENDING', 'SUBMITTED', 'APPROVED', 'CHANGES_REQUESTED')),
    submitted_by UUID REFERENCES auth.users(id),
    submitted_at TIMESTAMPTZ,
    evaluated_at TIMESTAMPTZ,
    revision INTEGER NOT NULL DEFAULT 0 CHECK (revision >= 0),
    updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_deliverables_project ON projects.deliverables(project_id);

CREATE TABLE projects.deliverable_evaluations (
    id UUID PRIMARY KEY,
    deliverable_id UUID NOT NULL REFERENCES projects.deliverables(id) ON DELETE CASCADE,
    project_id UUID NOT NULL REFERENCES projects.projects(id) ON DELETE CASCADE,
    document_id UUID NOT NULL REFERENCES projects.project_documents(id) ON DELETE RESTRICT,
    revision INTEGER NOT NULL CHECK (revision >= 1),
    mentor_id UUID NOT NULL REFERENCES auth.users(id),
    rubric_id UUID NOT NULL REFERENCES projects.rubrics(id),
    total_score NUMERIC(5,2) NOT NULL CHECK (total_score BETWEEN 0 AND 10),
    general_comment VARCHAR(2000) NOT NULL,
    decision VARCHAR(24) NOT NULL CHECK (decision IN ('APPROVED', 'CHANGES_REQUESTED')),
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_deliverable_evaluations_mentor_time ON projects.deliverable_evaluations(mentor_id, created_at DESC);

CREATE TABLE projects.deliverable_scores (
    evaluation_id UUID NOT NULL REFERENCES projects.deliverable_evaluations(id) ON DELETE CASCADE,
    criterion_id UUID NOT NULL REFERENCES projects.rubric_criteria(id),
    score NUMERIC(5,2) NOT NULL CHECK (score >= 0),
    comment VARCHAR(1000),
    PRIMARY KEY (evaluation_id, criterion_id)
);
