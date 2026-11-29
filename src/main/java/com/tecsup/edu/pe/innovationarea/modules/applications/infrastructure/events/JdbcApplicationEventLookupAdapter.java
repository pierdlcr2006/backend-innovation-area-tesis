package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationRequirementsContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcApplicationEventLookupAdapter implements ApplicationEventLookupPort {

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public JdbcApplicationEventLookupAdapter(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Override
    public Optional<String> findOpenEditionEventType(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT event.event_type
                  FROM events.event_editions edition
                  JOIN events.innovation_events event ON event.id = edition.event_id
                 WHERE edition.id = ?
                   AND edition.status = 'OPEN'
                   AND event.active = TRUE
                """, rs -> rs.next() ? Optional.of(rs.getString("event_type")) : Optional.empty(), editionId);
    }

    @Override
    public Optional<UUID> findActiveOpenCallIdForEdition(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT id
                  FROM events.calls_for_applications
                 WHERE edition_id = ?
                   AND status = 'OPEN'
                   AND ? BETWEEN start_date AND end_date
                 ORDER BY created_at DESC
                 LIMIT 1
                """, rs -> rs.next() ? Optional.of(rs.getObject("id", UUID.class)) : Optional.empty(),
                editionId, LocalDate.now(clock));
    }

    @Override
    public List<UUID> findOpenChallengeIdsForEdition(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT id
                  FROM events.challenges
                 WHERE edition_id = ?
                   AND status = 'OPEN'
                 ORDER BY created_at DESC
                """, (rs, rowNum) -> rs.getObject("id", UUID.class), editionId);
    }

    @Override
    public boolean existsOpenCallForEdition(UUID callId, UUID editionId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.calls_for_applications
                     WHERE id = ?
                       AND edition_id = ?
                       AND status = 'OPEN'
                       AND ? BETWEEN start_date AND end_date
                )
                """, Boolean.class, callId, editionId, LocalDate.now(clock));
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsOpenChallengeForEdition(UUID challengeId, UUID editionId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.challenges
                     WHERE id = ?
                       AND edition_id = ?
                       AND status = 'OPEN'
                )
                """, Boolean.class, challengeId, editionId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Optional<ApplicationRequirementsContext> findRequirementsContext(UUID editionId, UUID callId, UUID challengeId) {
        return jdbcTemplate.query("""
                SELECT event.event_type,
                       event.name AS event_name,
                       edition.id AS edition_id,
                       edition.name AS edition_name,
                       edition.start_date AS edition_start_date,
                       edition.end_date AS edition_end_date,
                       call.id AS call_id,
                       call.title AS call_title,
                       call.description AS call_description,
                       call.start_date AS call_start_date,
                       call.end_date AS call_end_date,
                       call.rules_text,
                       call.requirements_text,
                       call.max_team_size,
                       challenge.id AS challenge_id,
                       challenge.title AS challenge_title,
                       challenge.problem_statement,
                       challenge.expected_outcome,
                       challenge.sponsor,
                       challenge.innovation_line_code
                  FROM events.event_editions edition
                  JOIN events.innovation_events event ON event.id = edition.event_id
             LEFT JOIN events.calls_for_applications call
                    ON call.id = CAST(? AS uuid) AND call.edition_id = edition.id
             LEFT JOIN events.challenges challenge
                    ON challenge.id = CAST(? AS uuid) AND challenge.edition_id = edition.id
                 WHERE edition.id = ?
                   AND edition.status = 'OPEN'
                   AND event.active = TRUE
                """, rs -> rs.next() ? Optional.of(new ApplicationRequirementsContext(
                        rs.getString("event_type"),
                        rs.getString("event_name"),
                        rs.getObject("edition_id", UUID.class),
                        rs.getString("edition_name"),
                        rs.getObject("edition_start_date", LocalDate.class),
                        rs.getObject("edition_end_date", LocalDate.class),
                        rs.getObject("call_id", UUID.class),
                        rs.getString("call_title"),
                        rs.getString("call_description"),
                        rs.getObject("call_start_date", LocalDate.class),
                        rs.getObject("call_end_date", LocalDate.class),
                        rs.getString("rules_text"),
                        rs.getString("requirements_text"),
                        rs.getObject("max_team_size", Integer.class),
                        rs.getObject("challenge_id", UUID.class),
                        rs.getString("challenge_title"),
                        rs.getString("problem_statement"),
                        rs.getString("expected_outcome"),
                        rs.getString("sponsor"),
                        rs.getString("innovation_line_code")
                )) : Optional.empty(), callId, challengeId, editionId);
    }

    @Override
    public Optional<Integer> findCallMaxTeamSize(UUID callId) {
        if (callId == null) {
            return Optional.empty();
        }
        return jdbcTemplate.query("""
                SELECT max_team_size
                  FROM events.calls_for_applications
                 WHERE id = ?
                """, rs -> rs.next() ? Optional.ofNullable(rs.getObject("max_team_size", Integer.class))
                : Optional.empty(), callId);
    }
}
