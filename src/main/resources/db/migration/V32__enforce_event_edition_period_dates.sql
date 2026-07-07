ALTER TABLE events.event_editions
    ADD CONSTRAINT chk_event_editions_period_dates
    CHECK (
        (
            period = 'MID_YEAR'
            AND start_date >= make_date(event_year, 1, 1)
            AND end_date <= make_date(event_year, 6, 30)
        )
        OR
        (
            period = 'END_YEAR'
            AND start_date >= make_date(event_year, 7, 1)
            AND end_date <= make_date(event_year, 12, 31)
        )
    ) NOT VALID;
