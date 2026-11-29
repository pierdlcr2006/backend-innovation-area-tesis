package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.NextSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorSessionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcMentorSessionRepositoryAdapter implements MentorSessionRepositoryPort {
    private static final String UPCOMING_FOR_MENTOR = """
              FROM projects.mentor_sessions s
              JOIN projects.projects p ON p.id = s.project_id AND p.deleted = FALSE
             WHERE s.mentor_id = ? AND s.status = 'SCHEDULED' AND s.starts_at >= ?
               AND EXISTS (SELECT 1 FROM projects.project_members m
                            WHERE m.project_id = s.project_id AND m.user_id = s.mentor_id
                              AND m.role = 'MENTOR' AND m.active = TRUE)
            """;
    private final JdbcTemplate jdbc;

    public JdbcMentorSessionRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void lockMentor(UUID mentorId) {
        jdbc.queryForObject("SELECT id FROM auth.users WHERE id = ? FOR UPDATE", UUID.class, mentorId);
    }

    @Override
    public boolean overlaps(UUID mentorId, Instant start, Instant end, UUID excludingSessionId) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM projects.mentor_sessions
                 WHERE mentor_id = ? AND status = 'SCHEDULED'
                   AND starts_at < ? AND ends_at > ? AND (?::uuid IS NULL OR id <> ?::uuid)
                """, Integer.class, mentorId, Timestamp.from(end), Timestamp.from(start),
                excludingSessionId, excludingSessionId);
        return count != null && count > 0;
    }

    @Override
    public MentorSession save(MentorSession session) {
        int updated = jdbc.update("""
                UPDATE projects.mentor_sessions SET starts_at = ?, ends_at = ?, duration_minutes = ?,
                       modality = ?, meeting_url = ?, agenda = ?, status = ?, minutes_text = ?,
                       agreements = ?, minutes_document_id = ?, updated_at = ?, attendee_notes = ?, commitments = ?, follow_up_date = ? WHERE id = ?
                """, Timestamp.from(session.startsAt()), Timestamp.from(session.endsAt()), session.durationMinutes(),
                session.modality().name(), session.meetingUrl(), session.agenda(), session.status().name(),
                session.minutesText(), session.agreements(), session.minutesDocumentId(),
                Timestamp.from(session.updatedAt()), session.attendeeNotes(), session.commitments(), session.followUpDate(), session.id());
        if (updated == 0) {
            jdbc.update("""
                    INSERT INTO projects.mentor_sessions
                    (id, project_id, mentor_id, starts_at, ends_at, duration_minutes, modality, meeting_url,
                     agenda, status, minutes_text, agreements, minutes_document_id, created_at, updated_at,
                     attendee_notes, commitments, follow_up_date)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, session.id(), session.projectId(), session.mentorId(), Timestamp.from(session.startsAt()),
                    Timestamp.from(session.endsAt()), session.durationMinutes(), session.modality().name(),
                    session.meetingUrl(), session.agenda(), session.status().name(), session.minutesText(),
                    session.agreements(), session.minutesDocumentId(), Timestamp.from(session.createdAt()),
                    Timestamp.from(session.updatedAt()), session.attendeeNotes(), session.commitments(), session.followUpDate());
        }
        jdbc.update("DELETE FROM projects.mentor_session_attendees WHERE session_id = ?", session.id());
        for (UUID attendee : session.attendeeIds()) {
            jdbc.update("INSERT INTO projects.mentor_session_attendees(session_id, user_id) VALUES (?, ?)",
                    session.id(), attendee);
        }
        return session;
    }

    @Override
    public Optional<MentorSession> findById(UUID sessionId) {
        return jdbc.query("SELECT * FROM projects.mentor_sessions WHERE id = ?", this::map, sessionId)
                .stream().findFirst();
    }

    @Override
    public List<MentorSession> findByProject(UUID projectId) {
        return jdbc.query("SELECT * FROM projects.mentor_sessions WHERE project_id = ? ORDER BY starts_at DESC",
                this::map, projectId);
    }

    @Override
    public List<MentorSession> findByMentor(UUID mentorId, Instant from, Instant to) {
        return jdbc.query("""
                SELECT * FROM projects.mentor_sessions WHERE mentor_id = ?
                  AND (?::timestamptz IS NULL OR starts_at >= ?::timestamptz)
                  AND (?::timestamptz IS NULL OR starts_at < ?::timestamptz)
                ORDER BY starts_at DESC
                """, this::map, mentorId, from == null ? null : Timestamp.from(from),
                from == null ? null : Timestamp.from(from), to == null ? null : Timestamp.from(to),
                to == null ? null : Timestamp.from(to));
    }

    @Override
    public int countUpcomingForActiveMentor(UUID mentorId, Instant from, Instant to) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) " + UPCOMING_FOR_MENTOR + "AND s.starts_at < ?",
                Integer.class, mentorId, Timestamp.from(from), Timestamp.from(to));
        return count == null ? 0 : count;
    }

    @Override
    public Optional<NextSession> findNextForActiveMentor(UUID mentorId, Instant from) {
        return jdbc.query("SELECT s.id, p.id AS project_id, p.name AS project_name, s.starts_at, s.modality "
                        + UPCOMING_FOR_MENTOR + "ORDER BY s.starts_at, s.id LIMIT 1",
                (rs, row) -> new NextSession(rs.getObject("id", UUID.class), rs.getObject("project_id", UUID.class),
                        rs.getString("project_name"), rs.getTimestamp("starts_at").toInstant(), rs.getString("modality")),
                mentorId, Timestamp.from(from)).stream().findFirst();
    }

    private MentorSession map(ResultSet rs, int row) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        var attendees = new HashSet<UUID>();
        attendees.addAll(jdbc.query("SELECT user_id FROM projects.mentor_session_attendees WHERE session_id = ?",
                (result, index) -> result.getObject(1, UUID.class), id));
        return new MentorSession(id, rs.getObject("project_id", UUID.class), rs.getObject("mentor_id", UUID.class),
                rs.getTimestamp("starts_at").toInstant(), rs.getInt("duration_minutes"),
                MentorSession.Modality.valueOf(rs.getString("modality")), rs.getString("meeting_url"),
                rs.getString("agenda"), MentorSession.Status.valueOf(rs.getString("status")), attendees,
                rs.getString("minutes_text"), rs.getString("agreements"),
                rs.getObject("minutes_document_id", UUID.class), rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant(), rs.getString("attendee_notes"),
                rs.getString("commitments"), rs.getObject("follow_up_date", LocalDate.class));
    }
}
