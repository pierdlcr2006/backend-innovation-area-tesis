CREATE SCHEMA IF NOT EXISTS applications;

CREATE TABLE applications.project_applications (
    id UUID PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    problem VARCHAR(2000),
    solution VARCHAR(3000) NOT NULL,
    expected_impact VARCHAR(2000),
    origin_type VARCHAR(40) NOT NULL,
    status VARCHAR(40) NOT NULL,
    event_edition_id UUID REFERENCES events.event_editions(id),
    call_id UUID REFERENCES events.calls_for_applications(id),
    challenge_id UUID REFERENCES events.challenges(id),
    innovation_line_code VARCHAR(80),
    campus_code VARCHAR(40) NOT NULL,
    career_code VARCHAR(80),
    applicant_user_id UUID NOT NULL REFERENCES auth.users(id),
    teacher_referrer_user_id UUID REFERENCES auth.users(id),
    created_by UUID NOT NULL REFERENCES auth.users(id),
    updated_by UUID NOT NULL REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    submitted_at TIMESTAMPTZ,
    CONSTRAINT chk_project_applications_origin_type CHECK (origin_type IN ('OPEN_CALL', 'TEACHER_REFERRAL', 'CHALLENGE')),
    CONSTRAINT chk_project_applications_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'PRE_SELECTED', 'ACCEPTED', 'REJECTED', 'WITHDRAWN', 'CONVERTED_TO_PROJECT')),
    CONSTRAINT chk_project_applications_open_call_scope CHECK (origin_type <> 'OPEN_CALL' OR call_id IS NOT NULL),
    CONSTRAINT chk_project_applications_challenge_scope CHECK (origin_type <> 'CHALLENGE' OR challenge_id IS NOT NULL),
    CONSTRAINT chk_project_applications_teacher_scope CHECK (origin_type <> 'TEACHER_REFERRAL' OR teacher_referrer_user_id IS NOT NULL)
);

CREATE TABLE applications.application_members (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES applications.project_applications(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id),
    role VARCHAR(40) NOT NULL,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120) NOT NULL,
    institutional_email VARCHAR(180),
    personal_email VARCHAR(180),
    dni VARCHAR(20) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    campus_code VARCHAR(40),
    career_code VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_application_members_role CHECK (role IN ('LEADER', 'MEMBER', 'MENTOR', 'TEACHER_REFERRER'))
);

CREATE TABLE applications.application_documents (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES applications.project_applications(id) ON DELETE CASCADE,
    file_name VARCHAR(260) NOT NULL,
    file_url VARCHAR(700) NOT NULL,
    content_type VARCHAR(120),
    file_size BIGINT NOT NULL DEFAULT 0,
    document_type VARCHAR(40) NOT NULL,
    uploaded_by UUID NOT NULL REFERENCES auth.users(id),
    uploaded_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_application_documents_type CHECK (document_type IN ('PROPOSAL', 'ANNEX', 'EVIDENCE')),
    CONSTRAINT chk_application_documents_file_size CHECK (file_size >= 0)
);

CREATE TABLE applications.application_reviews (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES applications.project_applications(id) ON DELETE CASCADE,
    reviewer_id UUID NOT NULL REFERENCES auth.users(id),
    decision VARCHAR(40) NOT NULL,
    score INTEGER,
    comments VARCHAR(2000),
    reviewed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_application_reviews_decision CHECK (decision IN ('UNDER_REVIEW', 'PRE_SELECTED', 'ACCEPTED', 'REJECTED')),
    CONSTRAINT chk_application_reviews_score CHECK (score IS NULL OR (score >= 0 AND score <= 100))
);

CREATE INDEX ix_project_applications_status ON applications.project_applications(status);
CREATE INDEX ix_project_applications_origin ON applications.project_applications(origin_type);
CREATE INDEX ix_project_applications_event_edition ON applications.project_applications(event_edition_id);
CREATE INDEX ix_project_applications_call ON applications.project_applications(call_id);
CREATE INDEX ix_project_applications_challenge ON applications.project_applications(challenge_id);
CREATE INDEX ix_project_applications_applicant ON applications.project_applications(applicant_user_id);
CREATE INDEX ix_project_applications_campus ON applications.project_applications(campus_code);
CREATE INDEX ix_project_applications_line ON applications.project_applications(innovation_line_code);
CREATE INDEX ix_project_applications_created_at ON applications.project_applications(created_at DESC);
CREATE INDEX ix_project_applications_title_lower ON applications.project_applications(LOWER(title));

CREATE INDEX ix_application_members_application ON applications.application_members(application_id);
CREATE INDEX ix_application_members_user ON applications.application_members(user_id);
CREATE INDEX ix_application_members_dni ON applications.application_members(dni);
CREATE INDEX ix_application_documents_application ON applications.application_documents(application_id);
CREATE INDEX ix_application_reviews_application ON applications.application_reviews(application_id);

INSERT INTO auth.roles (id, code, name, description, active)
VALUES ('10000000-0000-0000-0000-000000000008', 'APPLICANT', 'Applicant', 'Default applicant role for institutional project applications', TRUE)
ON CONFLICT (code) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000090', 'APPLICATION_CREATE', 'APPLICATIONS', 'Create institutional project applications', TRUE),
('20000000-0000-0000-0000-000000000091', 'APPLICATION_READ_OWN', 'APPLICATIONS', 'Read own project applications', TRUE),
('20000000-0000-0000-0000-000000000092', 'APPLICATION_UPDATE_OWN', 'APPLICATIONS', 'Update own project applications and upload documents', TRUE),
('20000000-0000-0000-0000-000000000093', 'APPLICATION_SUBMIT', 'APPLICATIONS', 'Submit own project applications for review', TRUE),
('20000000-0000-0000-0000-000000000094', 'APPLICATION_REVIEW', 'APPLICATIONS', 'Review institutional project applications', TRUE),
('20000000-0000-0000-0000-000000000095', 'APPLICATION_ACCEPT', 'APPLICATIONS', 'Accept project applications', TRUE),
('20000000-0000-0000-0000-000000000096', 'APPLICATION_REJECT', 'APPLICATIONS', 'Reject project applications', TRUE),
('20000000-0000-0000-0000-000000000097', 'APPLICATION_CONVERT_TO_PROJECT', 'APPLICATIONS', 'Convert accepted applications into formal projects', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'APPLICATIONS'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'APPLICATION_CREATE',
    'APPLICATION_READ_OWN',
    'APPLICATION_UPDATE_OWN',
    'APPLICATION_SUBMIT',
    'APPLICATION_REVIEW',
    'APPLICATION_ACCEPT',
    'APPLICATION_REJECT'
)
WHERE r.code = 'INNOVATION_COORDINATOR'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'APPLICATION_CREATE',
    'APPLICATION_READ_OWN',
    'APPLICATION_UPDATE_OWN',
    'APPLICATION_SUBMIT'
)
WHERE r.code IN ('APPLICANT', 'STUDENT', 'GUEST')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'APPLICATION_CREATE',
    'APPLICATION_READ_OWN',
    'APPLICATION_UPDATE_OWN',
    'APPLICATION_SUBMIT',
    'APPLICATION_REVIEW'
)
WHERE r.code = 'TEACHER'
ON CONFLICT (role_id, permission_id) DO NOTHING;
