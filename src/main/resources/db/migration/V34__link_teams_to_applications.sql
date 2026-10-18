CREATE TABLE teams.application_teams (
    application_id UUID PRIMARY KEY,
    team_id UUID NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_application_teams_application FOREIGN KEY (application_id)
        REFERENCES applications.project_applications (id),
    CONSTRAINT fk_application_teams_team FOREIGN KEY (team_id)
        REFERENCES teams.teams (id)
);
