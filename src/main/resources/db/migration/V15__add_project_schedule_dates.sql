ALTER TABLE projects.projects
    ADD COLUMN start_date DATE,
    ADD COLUMN end_date DATE;

ALTER TABLE projects.projects
    ADD CONSTRAINT ck_projects_schedule_date_range
    CHECK (start_date IS NULL OR end_date IS NULL OR start_date <= end_date);

CREATE INDEX ix_projects_projects_start_date ON projects.projects (start_date);
CREATE INDEX ix_projects_projects_end_date ON projects.projects (end_date);
