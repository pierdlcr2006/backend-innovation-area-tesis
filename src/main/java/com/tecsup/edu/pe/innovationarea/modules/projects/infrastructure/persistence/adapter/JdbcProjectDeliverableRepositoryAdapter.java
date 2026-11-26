package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableEvaluationPage;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.PendingEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDeliverableRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcProjectDeliverableRepositoryAdapter implements ProjectDeliverableRepositoryPort {
    private static final String PENDING_FOR_MENTOR = """
              FROM projects.deliverables d
              JOIN projects.projects p ON p.id = d.project_id AND p.deleted = FALSE
              JOIN projects.project_stages s ON s.id = d.id AND s.project_id = p.id
             WHERE d.status = 'SUBMITTED'
               AND EXISTS (SELECT 1 FROM projects.project_members m
                            WHERE m.project_id = p.id AND m.user_id = ?
                              AND m.role = 'MENTOR' AND m.active = TRUE)
            """;
    private final JdbcTemplate jdbc;

    public JdbcProjectDeliverableRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void lockProject(UUID projectId) {
        jdbc.query("SELECT id FROM projects.projects WHERE id = ? FOR UPDATE",
                (rs, row) -> rs.getObject(1, UUID.class), projectId);
    }

    @Override
    public List<ProjectDeliverable> findByProject(UUID projectId) {
        return jdbc.query("SELECT * FROM projects.deliverables WHERE project_id = ?", this::map, projectId);
    }

    @Override
    public Optional<ProjectDeliverable> findById(UUID stageId) {
        return jdbc.query("SELECT * FROM projects.deliverables WHERE id = ?", this::map, stageId)
                .stream().findFirst();
    }

    @Override
    public Map<UUID, DeliverableEvaluation> findLatestEvaluationsByProject(UUID projectId) {
        return jdbc.query("""
                SELECT DISTINCT ON (deliverable_id) * FROM projects.deliverable_evaluations
                 WHERE project_id = ? ORDER BY deliverable_id, created_at DESC, id DESC
                """, this::mapEvaluation, projectId).stream()
                .collect(Collectors.toMap(DeliverableEvaluation::deliverableId, item -> item));
    }

    @Override
    public void save(ProjectDeliverable deliverable) {
        int updated = jdbc.update("""
                UPDATE projects.deliverables SET document_id = ?, status = ?, submitted_by = ?,
                       submitted_at = ?, evaluated_at = ?, revision = ?, updated_at = ? WHERE id = ?
                """, deliverable.documentId(), deliverable.status().name(), deliverable.submittedBy(),
                timestamp(deliverable.submittedAt()), timestamp(deliverable.evaluatedAt()),
                deliverable.revision(), timestamp(deliverable.updatedAt()), deliverable.id());
        if (updated == 0) {
            jdbc.update("""
                    INSERT INTO projects.deliverables
                    (id, project_id, document_id, status, submitted_by, submitted_at, evaluated_at, revision, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, deliverable.id(), deliverable.projectId(), deliverable.documentId(),
                    deliverable.status().name(), deliverable.submittedBy(), timestamp(deliverable.submittedAt()),
                    timestamp(deliverable.evaluatedAt()), deliverable.revision(), timestamp(deliverable.updatedAt()));
        }
    }

    @Override
    public boolean documentInUse(UUID documentId) {
        Integer count = jdbc.queryForObject("""
                SELECT (SELECT COUNT(*) FROM projects.deliverables WHERE document_id = ?)
                     + (SELECT COUNT(*) FROM projects.deliverable_evaluations WHERE document_id = ?)
                """, Integer.class, documentId, documentId);
        return count != null && count > 0;
    }

    @Override
    public int countPendingForActiveMentor(UUID mentorId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) " + PENDING_FOR_MENTOR, Integer.class, mentorId);
        return count == null ? 0 : count;
    }

    @Override
    public Optional<PendingEvaluation> findOldestPendingForActiveMentor(UUID mentorId) {
        return jdbc.query("SELECT d.id, p.id AS project_id, p.name AS project_name, s.name AS stage_name, d.submitted_at "
                        + PENDING_FOR_MENTOR + "ORDER BY d.submitted_at ASC NULLS LAST, d.id LIMIT 1",
                (rs, row) -> new PendingEvaluation(rs.getObject("id", UUID.class), rs.getObject("project_id", UUID.class),
                        rs.getString("project_name"), rs.getString("stage_name"), instant(rs, "submitted_at")),
                mentorId).stream().findFirst();
    }

    @Override
    public void saveEvaluation(DeliverableEvaluation evaluation) {
        jdbc.update("""
                INSERT INTO projects.deliverable_evaluations
                (id, deliverable_id, project_id, document_id, revision, mentor_id, rubric_id, total_score,
                 general_comment, decision, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, evaluation.id(), evaluation.deliverableId(), evaluation.projectId(),
                evaluation.documentId(), evaluation.revision(),
                evaluation.mentorId(), evaluation.rubricId(), evaluation.totalScore(),
                evaluation.generalComment(), evaluation.decision().name(), timestamp(evaluation.createdAt()));
        for (ProjectRubric.Score score : evaluation.scores()) {
            jdbc.update("""
                    INSERT INTO projects.deliverable_scores (evaluation_id, criterion_id, score, comment)
                    VALUES (?, ?, ?, ?)
                    """, evaluation.id(), score.criterionId(), score.score(), score.comment());
        }
    }

    @Override
    public DeliverableEvaluationPage findEvaluationsByMentor(UUID mentorId, UUID projectId, int page, int size) {
        Long count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM projects.deliverable_evaluations
                 WHERE mentor_id = ? AND (?::uuid IS NULL OR project_id = ?::uuid)
                """, Long.class, mentorId, projectId, projectId);
        List<DeliverableEvaluation> content = jdbc.query("""
                SELECT * FROM projects.deliverable_evaluations
                 WHERE mentor_id = ? AND (?::uuid IS NULL OR project_id = ?::uuid)
                 ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?
                """, this::mapEvaluation, mentorId, projectId, projectId, size, page * size);
        long total = count == null ? 0 : count;
        return new DeliverableEvaluationPage(content, page, size, total,
                (int) ((total + size - 1) / size));
    }

    private ProjectDeliverable map(ResultSet rs, int row) throws SQLException {
        return new ProjectDeliverable(rs.getObject("id", UUID.class), rs.getObject("project_id", UUID.class),
                rs.getObject("document_id", UUID.class), ProjectDeliverable.Status.valueOf(rs.getString("status")),
                rs.getObject("submitted_by", UUID.class), instant(rs, "submitted_at"),
                instant(rs, "evaluated_at"), rs.getInt("revision"), instant(rs, "updated_at"));
    }

    private DeliverableEvaluation mapEvaluation(ResultSet rs, int row) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        var scores = jdbc.query("SELECT criterion_id, score, comment FROM projects.deliverable_scores WHERE evaluation_id = ?",
                (criterion, index) -> new ProjectRubric.Score(criterion.getObject("criterion_id", UUID.class),
                        criterion.getBigDecimal("score"), criterion.getString("comment")), id);
        return new DeliverableEvaluation(id, rs.getObject("deliverable_id", UUID.class),
                rs.getObject("project_id", UUID.class), rs.getObject("document_id", UUID.class),
                rs.getInt("revision"), rs.getObject("mentor_id", UUID.class),
                rs.getObject("rubric_id", UUID.class), rs.getBigDecimal("total_score"),
                rs.getString("general_comment"), ProjectDeliverable.Status.valueOf(rs.getString("decision")),
                scores, instant(rs, "created_at"));
    }

    private Timestamp timestamp(java.time.Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    private java.time.Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
