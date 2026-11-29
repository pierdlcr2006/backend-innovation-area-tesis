DROP INDEX IF EXISTS events.ux_calls_for_applications_edition_id;

CREATE INDEX IF NOT EXISTS idx_calls_edition_id
    ON events.calls_for_applications(edition_id);

CREATE UNIQUE INDEX IF NOT EXISTS ux_calls_for_applications_one_open_per_edition
    ON events.calls_for_applications(edition_id)
    WHERE status = 'OPEN';
