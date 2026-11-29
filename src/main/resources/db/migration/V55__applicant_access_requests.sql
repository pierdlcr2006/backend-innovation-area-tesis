CREATE TABLE auth.applicant_access_requests (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES auth.users(id),
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    approved_at TIMESTAMPTZ,
    approved_by UUID REFERENCES auth.users(id),
    CHECK ((approved_at IS NULL) = (approved_by IS NULL))
);

CREATE INDEX ix_applicant_access_pending
    ON auth.applicant_access_requests (requested_at, id) WHERE approved_at IS NULL;
