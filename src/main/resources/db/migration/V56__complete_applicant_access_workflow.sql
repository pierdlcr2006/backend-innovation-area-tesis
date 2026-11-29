ALTER TABLE auth.applicant_access_requests
    DROP CONSTRAINT applicant_access_requests_user_id_key,
    ADD COLUMN rejected_at TIMESTAMPTZ,
    ADD COLUMN rejected_by UUID REFERENCES auth.users(id),
    ADD COLUMN rejection_reason VARCHAR(500),
    ADD CHECK ((rejected_at IS NULL AND rejected_by IS NULL AND rejection_reason IS NULL)
        OR (rejected_at IS NOT NULL AND rejected_by IS NOT NULL AND length(trim(rejection_reason)) > 0 AND rejection_reason IS NOT NULL)),
    ADD CHECK (approved_at IS NULL OR rejected_at IS NULL);

CREATE UNIQUE INDEX uq_applicant_access_open ON auth.applicant_access_requests (user_id)
    WHERE rejected_at IS NULL;
CREATE INDEX ix_applicant_access_user_history ON auth.applicant_access_requests (user_id, requested_at DESC, id DESC);
DROP INDEX auth.ix_applicant_access_pending;
CREATE INDEX ix_applicant_access_pending ON auth.applicant_access_requests (requested_at, id)
    WHERE approved_at IS NULL AND rejected_at IS NULL;

-- Avisos configurables de revisión, respuestas y cierre de sesiones.
ALTER TABLE notifications.user_notifications DROP CONSTRAINT ck_user_notifications_event;
ALTER TABLE notifications.user_notifications
    ADD CONSTRAINT ck_user_notifications_event CHECK (event_type IN (
        'APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK', 'MENTOR_ASSIGNED',
        'DELIVERABLE_SUBMITTED', 'SESSION_SCHEDULED', 'SESSION_REMINDER',
        'PROJECT_DELAY_ALERT', 'REFERRAL_STATUS',
        'APPLICATION_SUBMITTED', 'MENTOR_ASSIGNMENT_RESPONDED', 'TEAM_INVITATION_RESPONDED', 'SESSION_CANCELLED', 'SESSION_COMPLETED', 'APPLICANT_ACCESS_REQUESTED', 'APPLICANT_ACCESS_DECIDED'));

ALTER TABLE notifications.notification_preferences DROP CONSTRAINT ck_notification_preferences_event;
ALTER TABLE notifications.notification_preferences
    ADD CONSTRAINT ck_notification_preferences_event CHECK (event_type IN (
        'APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK', 'MENTOR_ASSIGNED',
        'DELIVERABLE_SUBMITTED', 'SESSION_SCHEDULED', 'SESSION_REMINDER',
        'PROJECT_DELAY_ALERT', 'REFERRAL_STATUS',
        'APPLICATION_SUBMITTED', 'MENTOR_ASSIGNMENT_RESPONDED', 'TEAM_INVITATION_RESPONDED', 'SESSION_CANCELLED', 'SESSION_COMPLETED', 'APPLICANT_ACCESS_REQUESTED', 'APPLICANT_ACCESS_DECIDED'));
