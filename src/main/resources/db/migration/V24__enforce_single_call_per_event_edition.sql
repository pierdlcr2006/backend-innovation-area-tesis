WITH ranked_calls AS (
    SELECT
        id,
        edition_id,
        FIRST_VALUE(id) OVER (PARTITION BY edition_id ORDER BY created_at ASC, id ASC) AS kept_call_id,
        ROW_NUMBER() OVER (PARTITION BY edition_id ORDER BY created_at ASC, id ASC) AS row_number
    FROM events.calls_for_applications
),
duplicate_calls AS (
    SELECT id, kept_call_id
    FROM ranked_calls
    WHERE row_number > 1
)
UPDATE applications.project_applications application
SET call_id = duplicate_calls.kept_call_id
FROM duplicate_calls
WHERE application.call_id = duplicate_calls.id;

WITH ranked_calls AS (
    SELECT
        id,
        ROW_NUMBER() OVER (PARTITION BY edition_id ORDER BY created_at ASC, id ASC) AS row_number
    FROM events.calls_for_applications
)
DELETE FROM events.calls_for_applications call
USING ranked_calls
WHERE call.id = ranked_calls.id
  AND ranked_calls.row_number > 1;

DROP INDEX IF EXISTS events.idx_calls_edition_id;

CREATE UNIQUE INDEX ux_calls_for_applications_edition_id
    ON events.calls_for_applications(edition_id);
