CREATE SCHEMA IF NOT EXISTS notifications;

CREATE TABLE notifications.user_notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id),
    event_type VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    body VARCHAR(2000) NOT NULL,
    reference_type VARCHAR(40),
    reference_id UUID,
    read_at TIMESTAMPTZ,
    archived_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_user_notifications_event CHECK (event_type IN ('APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK'))
);

CREATE INDEX ix_user_notifications_center ON notifications.user_notifications(user_id, created_at DESC)
    WHERE archived_at IS NULL;
CREATE INDEX ix_user_notifications_history ON notifications.user_notifications(user_id, created_at DESC);

CREATE TABLE notifications.notification_preferences (
    user_id UUID NOT NULL REFERENCES auth.users(id),
    event_type VARCHAR(40) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (user_id, event_type),
    CONSTRAINT ck_notification_preferences_event CHECK (event_type IN ('APPLICATION_STATUS', 'TEAM_INVITATION', 'PROJECT_FEEDBACK'))
);
