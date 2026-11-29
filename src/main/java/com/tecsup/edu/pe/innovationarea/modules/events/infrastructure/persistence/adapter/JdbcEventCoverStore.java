package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventCoverStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcEventCoverStore implements EventCoverStore {
    private final JdbcTemplate jdbc;

    public JdbcEventCoverStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Owner owner, UUID id, byte[] jpeg) {
        String table = owner == Owner.EDITION ? "edition_covers" : "call_covers";
        jdbc.update("INSERT INTO events." + table + " (id, jpeg) VALUES (?, ?) "
                + "ON CONFLICT (id) DO UPDATE SET jpeg = EXCLUDED.jpeg", id, jpeg);
    }

    @Override
    public Optional<byte[]> read(Owner owner, UUID id, boolean includeUnpublished) {
        String source = owner == Owner.EDITION
                ? "events.edition_covers cover JOIN events.event_editions edition ON edition.id = cover.id "
                : "events.call_covers cover JOIN events.calls_for_applications call ON call.id = cover.id "
                  + "JOIN events.event_editions edition ON edition.id = call.edition_id ";
        String visibility = includeUnpublished ? ""
                : " AND event.active AND edition.status = 'OPEN'"
                  + (owner == Owner.CALL ? " AND call.status = 'OPEN'" : "");
        return jdbc.query("SELECT cover.jpeg FROM " + source
                + "JOIN events.innovation_events event ON event.id = edition.event_id WHERE cover.id = ?" + visibility,
                rs -> rs.next() ? Optional.of(rs.getBytes(1)) : Optional.empty(), id);
    }
}
