ALTER TABLE applications.project_applications
    DROP CONSTRAINT IF EXISTS chk_project_applications_status;

ALTER TABLE applications.project_applications
    ADD CONSTRAINT chk_project_applications_status CHECK (status IN (
        'DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'OBSERVED', 'PRE_SELECTED',
        'ACCEPTED', 'REJECTED', 'WITHDRAWN', 'CONVERTED_TO_PROJECT'));

ALTER TABLE applications.application_reviews
    DROP CONSTRAINT IF EXISTS chk_application_reviews_decision;

ALTER TABLE applications.application_reviews
    ADD CONSTRAINT chk_application_reviews_decision CHECK (decision IN (
        'UNDER_REVIEW', 'OBSERVED', 'PRE_SELECTED', 'ACCEPTED', 'REJECTED'));

CREATE INDEX IF NOT EXISTS ix_project_applications_status_updated
    ON applications.project_applications(status, updated_at DESC);
