CREATE TABLE events.edition_covers (
    id UUID PRIMARY KEY REFERENCES events.event_editions(id) ON DELETE CASCADE,
    jpeg BYTEA NOT NULL CHECK (octet_length(jpeg) BETWEEN 1 AND 2097152)
);

CREATE TABLE events.call_covers (
    id UUID PRIMARY KEY REFERENCES events.calls_for_applications(id) ON DELETE CASCADE,
    jpeg BYTEA NOT NULL CHECK (octet_length(jpeg) BETWEEN 1 AND 2097152)
);
