CREATE SCHEMA IF NOT EXISTS reports;

CREATE TABLE reports.report_schedules (
    id UUID PRIMARY KEY,
    report_type VARCHAR(30) NOT NULL,
    format VARCHAR(10) NOT NULL,
    cron_expression VARCHAR(120) NOT NULL,
    time_zone VARCHAR(80) NOT NULL,
    recipient_email VARCHAR(180) NOT NULL,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    date_from DATE,
    date_to DATE,
    campus_code VARCHAR(40),
    report_status VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    next_run_at TIMESTAMPTZ NOT NULL,
    last_run_at TIMESTAMPTZ,
    last_error VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_report_schedules_type CHECK (report_type IN ('APPLICATIONS', 'PARTICIPATION', 'CALLS', 'AI_AGENT')),
    CONSTRAINT ck_report_schedules_format CHECK (format IN ('PDF', 'XLSX')),
    CONSTRAINT ck_report_schedules_dates CHECK (date_from IS NULL OR date_to IS NULL OR date_from <= date_to)
);

CREATE INDEX ix_report_schedules_due ON reports.report_schedules(next_run_at) WHERE active = TRUE;
CREATE INDEX ix_report_schedules_creator ON reports.report_schedules(created_by, created_at DESC);
