-- Amplía tipos configurables sin cambiar las preferencias previas del usuario.
ALTER TABLE notifications.user_notifications DROP CONSTRAINT ck_user_notifications_event;
ALTER TABLE notifications.user_notifications
    ADD CONSTRAINT ck_user_notifications_event CHECK (event_type IN (
        'APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK', 'MENTOR_ASSIGNED',
        'DELIVERABLE_SUBMITTED', 'SESSION_SCHEDULED', 'SESSION_REMINDER',
        'PROJECT_DELAY_ALERT', 'REFERRAL_STATUS'));

ALTER TABLE notifications.notification_preferences DROP CONSTRAINT ck_notification_preferences_event;
ALTER TABLE notifications.notification_preferences
    ADD CONSTRAINT ck_notification_preferences_event CHECK (event_type IN (
        'APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK', 'MENTOR_ASSIGNED',
        'DELIVERABLE_SUBMITTED', 'SESSION_SCHEDULED', 'SESSION_REMINDER',
        'PROJECT_DELAY_ALERT', 'REFERRAL_STATUS'));
