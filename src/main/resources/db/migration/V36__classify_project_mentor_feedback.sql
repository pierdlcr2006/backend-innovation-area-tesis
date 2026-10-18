ALTER TABLE projects.project_comments
    ADD COLUMN comment_kind VARCHAR(30) NOT NULL DEFAULT 'GENERAL';

ALTER TABLE projects.project_comments
    ADD CONSTRAINT ck_project_comments_kind
        CHECK (comment_kind IN ('GENERAL', 'MENTOR_FEEDBACK'));
