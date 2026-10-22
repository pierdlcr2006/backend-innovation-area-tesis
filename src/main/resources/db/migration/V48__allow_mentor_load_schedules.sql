ALTER TABLE reports.report_schedules DROP CONSTRAINT ck_report_schedules_type;
ALTER TABLE reports.report_schedules ADD CONSTRAINT ck_report_schedules_type
    CHECK (report_type IN ('APPLICATIONS', 'PARTICIPATION', 'CALLS', 'AI_AGENT', 'MENTOR_LOAD'));
