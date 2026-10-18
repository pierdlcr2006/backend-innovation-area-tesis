ALTER TABLE teams.team_participations
    ADD COLUMN target_user_id UUID REFERENCES auth.users (id);

CREATE INDEX ix_team_participations_target_time
    ON teams.team_participations (team_id, target_user_id, occurred_at DESC);

CREATE TABLE teams.team_action_audit (
    id UUID PRIMARY KEY,
    actor_user_id UUID REFERENCES auth.users (id),
    http_method VARCHAR(10) NOT NULL,
    request_path VARCHAR(500) NOT NULL,
    response_status INTEGER NOT NULL,
    duration_ms BIGINT NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_team_action_duration CHECK (duration_ms >= 0)
);

CREATE INDEX ix_team_action_audit_actor_time
    ON teams.team_action_audit (actor_user_id, occurred_at DESC);
