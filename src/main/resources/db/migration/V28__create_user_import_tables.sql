CREATE SCHEMA IF NOT EXISTS users;

CREATE TABLE users.user_import_batches (
    id UUID PRIMARY KEY,
    original_file_name VARCHAR(260) NOT NULL,
    status VARCHAR(40) NOT NULL,
    total_rows INTEGER NOT NULL DEFAULT 0,
    valid_rows INTEGER NOT NULL DEFAULT 0,
    invalid_rows INTEGER NOT NULL DEFAULT 0,
    created_rows INTEGER NOT NULL DEFAULT 0,
    failed_rows INTEGER NOT NULL DEFAULT 0,
    error_message VARCHAR(1000),
    created_by UUID NOT NULL REFERENCES auth.users(id),
    confirmed_by UUID REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,
    CONSTRAINT chk_user_import_batches_status CHECK (status IN ('VALIDATED', 'PROCESSING', 'COMPLETED', 'COMPLETED_WITH_ERRORS', 'FAILED')),
    CONSTRAINT chk_user_import_batches_counts CHECK (
        total_rows >= 0 AND valid_rows >= 0 AND invalid_rows >= 0 AND created_rows >= 0 AND failed_rows >= 0
    )
);

CREATE TABLE users.user_import_rows (
    id UUID PRIMARY KEY,
    batch_id UUID NOT NULL REFERENCES users.user_import_batches(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL,
    status VARCHAR(40) NOT NULL,
    first_name VARCHAR(90),
    last_name VARCHAR(90),
    institutional_email VARCHAR(180),
    personal_email VARCHAR(180),
    dni VARCHAR(20),
    phone VARCHAR(40),
    campus_code VARCHAR(40),
    career_code VARCHAR(80),
    area_code VARCHAR(80),
    user_type VARCHAR(40),
    requested_status VARCHAR(40),
    resolved_provider VARCHAR(40),
    resolved_status VARCHAR(40),
    errors TEXT,
    created_user_id UUID REFERENCES auth.users(id),
    processed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_user_import_rows_status CHECK (status IN ('VALID', 'INVALID', 'CREATED', 'FAILED', 'SKIPPED')),
    CONSTRAINT ux_user_import_rows_batch_row UNIQUE (batch_id, row_number)
);

CREATE TABLE users.user_import_activation_outbox (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    email VARCHAR(180) NOT NULL,
    full_name VARCHAR(180) NOT NULL,
    status VARCHAR(40) NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(1000),
    next_attempt_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    sent_at TIMESTAMPTZ,
    CONSTRAINT chk_user_import_activation_outbox_status CHECK (status IN ('PENDING', 'SENT', 'FAILED')),
    CONSTRAINT chk_user_import_activation_outbox_attempts CHECK (attempts >= 0)
);

CREATE INDEX ix_user_import_batches_created_by ON users.user_import_batches(created_by);
CREATE INDEX ix_user_import_batches_status ON users.user_import_batches(status);
CREATE INDEX ix_user_import_batches_created_at ON users.user_import_batches(created_at DESC);

CREATE INDEX ix_user_import_rows_batch ON users.user_import_rows(batch_id);
CREATE INDEX ix_user_import_rows_status ON users.user_import_rows(status);
CREATE INDEX ix_user_import_rows_email ON users.user_import_rows(institutional_email);

CREATE INDEX ix_user_import_activation_outbox_status_next
    ON users.user_import_activation_outbox(status, next_attempt_at);

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000120', 'USER_IMPORT_TEMPLATE', 'USERS', 'Download bulk user import template', TRUE),
('20000000-0000-0000-0000-000000000121', 'USER_IMPORT_VALIDATE', 'USERS', 'Validate bulk user import files', TRUE),
('20000000-0000-0000-0000-000000000122', 'USER_IMPORT_READ', 'USERS', 'Read bulk user import batches and rows', TRUE),
('20000000-0000-0000-0000-000000000123', 'USER_IMPORT_CONFIRM', 'USERS', 'Confirm bulk user imports', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'USER_IMPORT_TEMPLATE',
    'USER_IMPORT_VALIDATE',
    'USER_IMPORT_READ',
    'USER_IMPORT_CONFIRM'
)
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;
