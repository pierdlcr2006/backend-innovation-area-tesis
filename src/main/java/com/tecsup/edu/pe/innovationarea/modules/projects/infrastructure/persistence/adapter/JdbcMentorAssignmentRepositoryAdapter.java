package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcMentorAssignmentRepositoryAdapter implements MentorAssignmentRepositoryPort {
    private final JdbcTemplate jdbc;

    public JdbcMentorAssignmentRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<MentorAssignment> findPendingByProjectForUpdate(UUID projectId) {
        jdbc.queryForObject("SELECT id FROM projects.projects WHERE id = ? FOR UPDATE", UUID.class, projectId);
        return jdbc.query("SELECT a.*, p.name AS project_name FROM projects.mentor_assignments a JOIN projects.projects p ON p.id = a.project_id WHERE a.project_id = ? AND a.status = 'PENDING' FOR UPDATE OF a",
                this::map, projectId).stream().findFirst();
    }

    @Override
    public List<MentorAssignment> findByMentor(UUID mentorId) {
        return jdbc.query("SELECT a.*, p.name AS project_name FROM projects.mentor_assignments a JOIN projects.projects p ON p.id = a.project_id WHERE a.mentor_id = ? AND p.deleted = FALSE ORDER BY a.assigned_at DESC",
                this::map, mentorId);
    }

    @Override
    public Optional<MentorAssignment> findOldestPendingByMentor(UUID mentorId) {
        return jdbc.query("""
                SELECT a.*, p.name AS project_name
                  FROM projects.mentor_assignments a
                  JOIN projects.projects p ON p.id = a.project_id AND p.deleted = FALSE
                 WHERE a.mentor_id = ? AND a.status = 'PENDING'
                 ORDER BY a.assigned_at, a.id
                 LIMIT 1
                """, this::map, mentorId).stream().findFirst();
    }

    @Override
    public MentorAssignment save(MentorAssignment assignment) {
        int updated = jdbc.update("UPDATE projects.mentor_assignments SET status = ?, responded_at = ? WHERE id = ? AND status = 'PENDING'",
                assignment.status().name(), assignment.respondedAt() == null ? null : Timestamp.from(assignment.respondedAt()), assignment.id());
        if (updated == 0 && assignment.status() == MentorAssignment.Status.PENDING) {
            jdbc.update("INSERT INTO projects.mentor_assignments (id, project_id, mentor_id, assigned_by, status, assigned_at) VALUES (?, ?, ?, ?, ?, ?)",
                    assignment.id(), assignment.projectId(), assignment.mentorId(), assignment.assignedBy(), assignment.status().name(),
                    Timestamp.from(assignment.assignedAt()));
        } else if (updated == 0) {
            throw new IllegalStateException("La asignación pendiente cambió durante la operación");
        }
        return assignment;
    }

    @Override
    public void supersedeAccepted(UUID projectId, UUID exceptAssignmentId) {
        jdbc.update("UPDATE projects.mentor_assignments SET status = 'SUPERSEDED' WHERE project_id = ? AND status = 'ACCEPTED' AND id <> ?",
                projectId, exceptAssignmentId);
    }

    @Override
    public void supersedeOpen(UUID projectId) {
        jdbc.update("UPDATE projects.mentor_assignments SET status = 'SUPERSEDED', responded_at = CURRENT_TIMESTAMP "
                + "WHERE project_id = ? AND status IN ('PENDING', 'ACCEPTED')", projectId);
    }

    private MentorAssignment map(ResultSet rs, int row) throws SQLException {
        Timestamp responded = rs.getTimestamp("responded_at");
        return new MentorAssignment(rs.getObject("id", UUID.class), rs.getObject("project_id", UUID.class), rs.getString("project_name"),
                rs.getObject("mentor_id", UUID.class), rs.getObject("assigned_by", UUID.class),
                MentorAssignment.Status.valueOf(rs.getString("status")), rs.getTimestamp("assigned_at").toInstant(),
                responded == null ? null : responded.toInstant());
    }
}
