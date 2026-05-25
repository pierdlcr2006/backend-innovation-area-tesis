CREATE SCHEMA IF NOT EXISTS teams;

CREATE TABLE teams.teams (
    id UUID PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    description VARCHAR(1200),
    campus_code VARCHAR(40) NOT NULL,
    tags VARCHAR(700),
    status VARCHAR(30) NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    version INTEGER NOT NULL,
    created_by UUID NOT NULL,
    updated_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_teams_created_by FOREIGN KEY (created_by) REFERENCES auth.users (id),
    CONSTRAINT fk_teams_updated_by FOREIGN KEY (updated_by) REFERENCES auth.users (id),
    CONSTRAINT ck_teams_version_positive CHECK (version > 0)
);

CREATE TABLE teams.team_members (
    id UUID PRIMARY KEY,
    team_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    joined_at TIMESTAMPTZ NOT NULL,
    removed_at TIMESTAMPTZ,
    CONSTRAINT fk_team_members_team FOREIGN KEY (team_id) REFERENCES teams.teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_team_members_user FOREIGN KEY (user_id) REFERENCES auth.users (id)
);

CREATE TABLE teams.team_invitations (
    id UUID PRIMARY KEY,
    team_id UUID NOT NULL,
    invited_user_id UUID NOT NULL,
    invited_by UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    message VARCHAR(700),
    expires_at TIMESTAMPTZ NOT NULL,
    responded_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_team_invitations_team FOREIGN KEY (team_id) REFERENCES teams.teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_team_invitations_invited_user FOREIGN KEY (invited_user_id) REFERENCES auth.users (id),
    CONSTRAINT fk_team_invitations_invited_by FOREIGN KEY (invited_by) REFERENCES auth.users (id)
);

CREATE TABLE teams.team_projects (
    id UUID PRIMARY KEY,
    team_id UUID NOT NULL,
    project_id UUID NOT NULL,
    linked_by UUID NOT NULL,
    linked_at TIMESTAMPTZ NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    unlinked_at TIMESTAMPTZ,
    CONSTRAINT fk_team_projects_team FOREIGN KEY (team_id) REFERENCES teams.teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_team_projects_project FOREIGN KEY (project_id) REFERENCES projects.projects (id),
    CONSTRAINT fk_team_projects_linked_by FOREIGN KEY (linked_by) REFERENCES auth.users (id)
);

CREATE TABLE teams.team_participations (
    id UUID PRIMARY KEY,
    team_id UUID NOT NULL,
    actor_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    description VARCHAR(700) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_team_participations_team FOREIGN KEY (team_id) REFERENCES teams.teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_team_participations_actor FOREIGN KEY (actor_id) REFERENCES auth.users (id)
);

CREATE INDEX ix_teams_status ON teams.teams (status);
CREATE INDEX ix_teams_campus ON teams.teams (campus_code);
CREATE INDEX ix_teams_deleted ON teams.teams (deleted);
CREATE INDEX ix_teams_created_at ON teams.teams (created_at);
CREATE INDEX ix_teams_name_lower ON teams.teams (LOWER(name));

CREATE INDEX ix_team_members_team ON teams.team_members (team_id);
CREATE INDEX ix_team_members_user ON teams.team_members (user_id);
CREATE INDEX ix_team_members_role ON teams.team_members (role);
CREATE UNIQUE INDEX ux_team_members_active_user ON teams.team_members (team_id, user_id) WHERE active = TRUE;

CREATE INDEX ix_team_invitations_team ON teams.team_invitations (team_id);
CREATE INDEX ix_team_invitations_invited_user ON teams.team_invitations (invited_user_id);
CREATE INDEX ix_team_invitations_status ON teams.team_invitations (status);
CREATE UNIQUE INDEX ux_team_invitations_pending_user ON teams.team_invitations (team_id, invited_user_id) WHERE status = 'PENDING';

CREATE INDEX ix_team_projects_team ON teams.team_projects (team_id);
CREATE INDEX ix_team_projects_project ON teams.team_projects (project_id);
CREATE UNIQUE INDEX ux_team_projects_active_project ON teams.team_projects (team_id, project_id) WHERE active = TRUE;

CREATE INDEX ix_team_participations_team_time ON teams.team_participations (team_id, occurred_at DESC);
CREATE INDEX ix_team_participations_actor ON teams.team_participations (actor_id);
