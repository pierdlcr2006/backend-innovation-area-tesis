CREATE SCHEMA IF NOT EXISTS events;

CREATE TABLE events.innovation_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(180) NOT NULL,
    description VARCHAR(1200),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    updated_by UUID NOT NULL REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE events.event_editions (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events.innovation_events(id) ON DELETE CASCADE,
    name VARCHAR(180) NOT NULL,
    event_year INTEGER NOT NULL,
    period VARCHAR(30) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    updated_by UUID NOT NULL REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_event_editions_event_year_period UNIQUE (event_id, event_year, period),
    CONSTRAINT chk_event_editions_year CHECK (event_year BETWEEN 2020 AND 2100),
    CONSTRAINT chk_event_editions_dates CHECK (end_date >= start_date)
);

CREATE TABLE events.calls_for_applications (
    id UUID PRIMARY KEY,
    edition_id UUID NOT NULL REFERENCES events.event_editions(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1200),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    rules_text TEXT,
    requirements_text TEXT,
    max_team_size INTEGER,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    updated_by UUID NOT NULL REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_calls_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_calls_max_team_size CHECK (max_team_size IS NULL OR max_team_size > 0)
);

CREATE TABLE events.challenges (
    id UUID PRIMARY KEY,
    edition_id UUID NOT NULL REFERENCES events.event_editions(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1200),
    problem_statement TEXT NOT NULL,
    expected_outcome TEXT,
    sponsor VARCHAR(180),
    innovation_line_code VARCHAR(80),
    status VARCHAR(30) NOT NULL,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    updated_by UUID NOT NULL REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_innovation_events_active ON events.innovation_events(active);
CREATE INDEX idx_event_editions_event_id ON events.event_editions(event_id);
CREATE INDEX idx_event_editions_status ON events.event_editions(status);
CREATE INDEX idx_calls_edition_id ON events.calls_for_applications(edition_id);
CREATE INDEX idx_calls_status_dates ON events.calls_for_applications(status, start_date, end_date);
CREATE INDEX idx_challenges_edition_id ON events.challenges(edition_id);
CREATE INDEX idx_challenges_status ON events.challenges(status);
