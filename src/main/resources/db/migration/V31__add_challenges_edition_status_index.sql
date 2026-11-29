CREATE INDEX IF NOT EXISTS idx_challenges_edition_status
    ON events.challenges(edition_id, status);
