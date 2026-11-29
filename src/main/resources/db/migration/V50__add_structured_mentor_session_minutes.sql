ALTER TABLE projects.mentor_sessions
    ADD COLUMN attendee_notes TEXT,
    ADD COLUMN commitments TEXT,
    ADD COLUMN follow_up_date DATE;
