package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeSourcePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class JdbcProjectKnowledgeSourceAdapter implements ProjectKnowledgeSourcePort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectKnowledgeSourceAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ProjectKnowledgeSource> collectProjectKnowledge(UUID projectId) {
        List<ProjectKnowledgeSource> sources = new ArrayList<>();
        sources.addAll(core(projectId));
        sources.addAll(documents(projectId));
        sources.addAll(stages(projectId));
        sources.addAll(kpis(projectId));
        sources.addAll(evaluations(projectId));
        sources.addAll(comments(projectId));
        return sources;
    }

    private List<ProjectKnowledgeSource> core(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id, p.name, p.description, p.executive_summary, p.status, p.campus_code, p.career_code,
                               p.tags, p.created_by, p.created_at, il.code AS innovation_line_code, il.name AS innovation_line_name,
                               owner.full_name AS owner_name
                          FROM projects.projects p
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                         WHERE p.id = :projectId
                           AND p.deleted = FALSE
                        """,
                params(projectId),
                (rs, rowNum) -> new ProjectKnowledgeSource(
                        rs.getObject("id", UUID.class),
                        rs.getString("name"),
                        KnowledgeSourceType.PROJECT_CORE,
                        rs.getObject("id", UUID.class),
                        "Project profile",
                        """
                                Project name: %s
                                Description: %s
                                Executive summary: %s
                                Status: %s
                                Campus: %s
                                Career: %s
                                Innovation line: %s - %s
                                Tags: %s
                                Submitted by: %s
                                Submitted at: %s
                                """.formatted(
                                rs.getString("name"),
                                rs.getString("description"),
                                nullToText(rs.getString("executive_summary")),
                                rs.getString("status"),
                                rs.getString("campus_code"),
                                rs.getString("career_code"),
                                rs.getString("innovation_line_code"),
                                rs.getString("innovation_line_name"),
                                nullToText(rs.getString("tags")),
                                rs.getString("owner_name"),
                                instant(rs, "created_at")
                        ),
                        Map.of("careerCode", rs.getString("career_code")),
                        rs.getObject("created_by", UUID.class),
                        rs.getString("owner_name"),
                        instant(rs, "created_at"),
                        null,
                        null,
                        null,
                        rs.getObject("created_by", UUID.class),
                        rs.getString("status"),
                        rs.getString("campus_code"),
                        rs.getString("innovation_line_code"),
                        null
                )
        );
    }

    private List<ProjectKnowledgeSource> documents(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               d.id, d.file_name, d.file_url, d.content_type, d.file_size, d.document_type, d.uploaded_by, d.uploaded_at,
                               uploader.full_name AS uploader_name
                          FROM projects.project_documents d
                          JOIN projects.projects p ON p.id = d.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users uploader ON uploader.id = d.uploaded_by
                         WHERE d.project_id = :projectId
                           AND p.deleted = FALSE
                         ORDER BY d.uploaded_at DESC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_DOCUMENT,
                        rs.getObject("id", UUID.class),
                        rs.getString("file_name"),
                        """
                                Project document metadata.
                                File name: %s
                                Document type: %s
                                Content type: %s
                                File size bytes: %s
                                File URL: %s
                                Uploaded by: %s
                                Uploaded at: %s
                                """.formatted(
                                rs.getString("file_name"),
                                rs.getString("document_type"),
                                nullToText(rs.getString("content_type")),
                                rs.getLong("file_size"),
                                rs.getString("file_url"),
                                rs.getString("uploader_name"),
                                instant(rs, "uploaded_at")
                        ),
                        Map.of("fileUrl", rs.getString("file_url"), "documentType", rs.getString("document_type")),
                        rs.getObject("uploaded_by", UUID.class),
                        rs.getString("uploader_name"),
                        instant(rs, "uploaded_at")
                )
        );
    }

    private List<ProjectKnowledgeSource> stages(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               s.id, s.name, s.description, s.start_date, s.end_date, s.completed, s.created_by AS stage_created_by,
                               s.created_at, creator.full_name AS creator_name
                          FROM projects.project_stages s
                          JOIN projects.projects p ON p.id = s.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users creator ON creator.id = s.created_by
                         WHERE s.project_id = :projectId
                           AND p.deleted = FALSE
                         ORDER BY s.order_index ASC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_STAGE,
                        rs.getObject("id", UUID.class),
                        "Stage: " + rs.getString("name"),
                        """
                                Project stage: %s
                                Description: %s
                                Start date: %s
                                End date: %s
                                Completed: %s
                                Created by: %s
                                Created at: %s
                                """.formatted(
                                rs.getString("name"),
                                nullToText(rs.getString("description")),
                                rs.getObject("start_date"),
                                rs.getObject("end_date"),
                                rs.getBoolean("completed"),
                                rs.getString("creator_name"),
                                instant(rs, "created_at")
                        ),
                        Map.of("completed", rs.getBoolean("completed")),
                        rs.getObject("stage_created_by", UUID.class),
                        rs.getString("creator_name"),
                        instant(rs, "created_at")
                )
        );
    }

    private List<ProjectKnowledgeSource> kpis(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               k.id, k.code, k.name, k.kpi_value, k.measured_at
                          FROM projects.project_kpis k
                          JOIN projects.projects p ON p.id = k.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                         WHERE k.project_id = :projectId
                           AND p.deleted = FALSE
                         ORDER BY k.measured_at DESC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_KPI,
                        rs.getObject("id", UUID.class),
                        "KPI: " + rs.getString("name"),
                        """
                                Project KPI.
                                Code: %s
                                Name: %s
                                Value: %s
                                Measured at: %s
                                """.formatted(rs.getString("code"), rs.getString("name"), rs.getString("kpi_value"), instant(rs, "measured_at")),
                        Map.of("kpiCode", rs.getString("code")),
                        rs.getObject("created_by", UUID.class),
                        rs.getString("owner_name"),
                        instant(rs, "measured_at")
                )
        );
    }

    private List<ProjectKnowledgeSource> evaluations(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               e.id, e.reviewer_id, e.score, e.comments, e.evaluated_at, reviewer.full_name AS reviewer_name
                          FROM projects.project_evaluations e
                          JOIN projects.projects p ON p.id = e.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users reviewer ON reviewer.id = e.reviewer_id
                         WHERE e.project_id = :projectId
                           AND p.deleted = FALSE
                         ORDER BY e.evaluated_at DESC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_EVALUATION,
                        rs.getObject("id", UUID.class),
                        "Evaluation by " + rs.getString("reviewer_name"),
                        """
                                Project evaluation.
                                Reviewer: %s
                                Score: %s
                                Comments: %s
                                Evaluated at: %s
                                """.formatted(rs.getString("reviewer_name"), rs.getBigDecimal("score"), nullToText(rs.getString("comments")), instant(rs, "evaluated_at")),
                        Map.of("score", rs.getBigDecimal("score")),
                        rs.getObject("reviewer_id", UUID.class),
                        rs.getString("reviewer_name"),
                        instant(rs, "evaluated_at")
                )
        );
    }

    private List<ProjectKnowledgeSource> comments(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               c.id, c.author_id, c.comment_text, c.created_at, author.full_name AS author_name
                          FROM projects.project_comments c
                          JOIN projects.projects p ON p.id = c.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users author ON author.id = c.author_id
                         WHERE c.project_id = :projectId
                           AND p.deleted = FALSE
                         ORDER BY c.created_at DESC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_COMMENT,
                        rs.getObject("id", UUID.class),
                        "Comment by " + rs.getString("author_name"),
                        """
                                Project comment.
                                Author: %s
                                Comment: %s
                                Created at: %s
                                """.formatted(rs.getString("author_name"), rs.getString("comment_text"), instant(rs, "created_at")),
                        Map.of(),
                        rs.getObject("author_id", UUID.class),
                        rs.getString("author_name"),
                        instant(rs, "created_at")
                )
        );
    }

    private ProjectKnowledgeSource source(ResultSet rs, KnowledgeSourceType type, UUID sourceId, String sourceName, String content, Map<String, Object> metadata, UUID submittedBy, String submittedByName, Instant submittedAt) throws SQLException {
        return new ProjectKnowledgeSource(
                rs.getObject("project_id", UUID.class),
                rs.getString("project_name"),
                type,
                sourceId,
                sourceName,
                content,
                metadata,
                submittedBy,
                submittedByName,
                submittedAt,
                submittedBy,
                submittedByName,
                submittedAt,
                rs.getObject("created_by", UUID.class),
                rs.getString("status"),
                rs.getString("campus_code"),
                rs.getString("innovation_line_code"),
                null
        );
    }

    private MapSqlParameterSource params(UUID projectId) {
        return new MapSqlParameterSource("projectId", projectId);
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static String nullToText(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
