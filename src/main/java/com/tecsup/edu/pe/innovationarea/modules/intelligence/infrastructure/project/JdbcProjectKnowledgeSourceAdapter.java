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
        sources.addAll(innovationLine(projectId));
        sources.addAll(documents(projectId));
        sources.addAll(teamMembers(projectId));
        return sources;
    }

    private List<ProjectKnowledgeSource> innovationLine(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id, p.name, p.description, p.executive_summary, p.status, p.campus_code, p.career_code,
                               p.tags, p.created_by, p.created_at, il.code AS innovation_line_code, il.name AS innovation_line_name,
                               il.description AS innovation_line_description, owner.full_name AS owner_name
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
                        KnowledgeSourceType.INNOVATION_LINE,
                        null,
                        "Innovation line: " + rs.getString("innovation_line_name"),
                        """
                                Project innovation line.
                                Project: %s
                                Line code: %s
                                Line name: %s
                                Line description: %s
                                Campus: %s
                                Career: %s
                                """.formatted(
                                rs.getString("name"),
                                rs.getString("innovation_line_code"),
                                rs.getString("innovation_line_name"),
                                nullToText(rs.getString("innovation_line_description")),
                                rs.getString("campus_code"),
                                rs.getString("career_code")
                        ),
                        Map.of("careerCode", rs.getString("career_code"), "lineCode", rs.getString("innovation_line_code")),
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

    private List<ProjectKnowledgeSource> teamMembers(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id, p.name AS project_name, p.status, p.campus_code, il.code AS innovation_line_code,
                               p.created_by, owner.full_name AS owner_name,
                               pm.id, pm.user_id, pm.role, pm.joined_at, u.full_name, u.email, u.user_type, u.campus_code AS user_campus_code,
                               u.career_code AS user_career_code, u.area_code AS user_area_code
                          FROM projects.project_members pm
                          JOIN projects.projects p ON p.id = pm.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users u ON u.id = pm.user_id
                         WHERE pm.project_id = :projectId
                           AND pm.active = TRUE
                           AND p.deleted = FALSE
                         ORDER BY pm.joined_at ASC
                        """,
                params(projectId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.PROJECT_TEAM_MEMBER,
                        rs.getObject("id", UUID.class),
                        "Team member: " + rs.getString("full_name"),
                        """
                                Project team member.
                                Name: %s
                                Email: %s
                                Project role: %s
                                User type: %s
                                Campus: %s
                                Career: %s
                                Area: %s
                                Joined at: %s
                                """.formatted(
                                rs.getString("full_name"),
                                rs.getString("email"),
                                rs.getString("role"),
                                rs.getString("user_type"),
                                nullToText(rs.getString("user_campus_code")),
                                nullToText(rs.getString("user_career_code")),
                                nullToText(rs.getString("user_area_code")),
                                instant(rs, "joined_at")
                        ),
                        Map.of("projectRole", rs.getString("role"), "userType", rs.getString("user_type")),
                        rs.getObject("user_id", UUID.class),
                        rs.getString("full_name"),
                        instant(rs, "joined_at")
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
