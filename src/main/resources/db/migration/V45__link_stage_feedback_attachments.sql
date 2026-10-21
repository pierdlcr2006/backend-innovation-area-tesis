ALTER TABLE projects.project_comments
    ADD COLUMN stage_id UUID REFERENCES projects.project_stages(id);

ALTER TABLE projects.project_documents
    ADD COLUMN feedback_id UUID REFERENCES projects.project_comments(id) DEFERRABLE INITIALLY DEFERRED;

CREATE INDEX ix_project_comments_stage ON projects.project_comments(stage_id) WHERE stage_id IS NOT NULL;
CREATE INDEX ix_project_documents_feedback ON projects.project_documents(feedback_id) WHERE feedback_id IS NOT NULL;
