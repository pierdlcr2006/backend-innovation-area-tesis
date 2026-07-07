CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE events.calls_for_applications
    ADD CONSTRAINT ex_calls_for_applications_no_date_overlap
    EXCLUDE USING gist (
        edition_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    );
