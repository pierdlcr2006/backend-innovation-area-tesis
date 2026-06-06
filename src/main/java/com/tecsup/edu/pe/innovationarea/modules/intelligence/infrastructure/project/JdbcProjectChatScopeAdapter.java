package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatDocumentContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatScopePort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.Optional;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

@Component
public class JdbcProjectChatScopeAdapter implements ProjectChatScopePort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectChatScopeAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsActiveProject(UUID projectId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                        SELECT EXISTS (
                            SELECT 1
                              FROM projects.projects
                             WHERE id = :projectId
                               AND deleted = FALSE
                        )
                        """,
                new MapSqlParameterSource("projectId", projectId),
                Boolean.class
        );
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Optional<ProjectChatContext> findContextByProjectId(UUID projectId) {
        var result = jdbcTemplate.query("""
                        SELECT p.id,
                               p.name,
                               p.description,
                               p.executive_summary,
                               p.status,
                               p.campus_code,
                               p.career_code,
                               il.code AS innovation_line_code,
                               il.name AS innovation_line_name,
                               il.description AS innovation_line_description
                          FROM projects.projects p
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                         WHERE p.id = :projectId
                           AND p.deleted = FALSE
                        """,
                new MapSqlParameterSource("projectId", projectId),
                (rs, rowNum) -> new ProjectChatContext(
                        rs.getObject("id", UUID.class),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("executive_summary"),
                        rs.getString("status"),
                        rs.getString("campus_code"),
                        rs.getString("career_code"),
                        rs.getString("innovation_line_code"),
                        rs.getString("innovation_line_name"),
                        rs.getString("innovation_line_description"),
                        documents(projectId)
                )
        );
        return result.stream().findFirst();
    }

    private List<ProjectChatDocumentContext> documents(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT d.id,
                               d.file_name,
                               d.document_type,
                               d.content_type,
                               d.file_size,
                               d.file_url,
                               d.uploaded_by,
                               uploader.full_name AS uploaded_by_name,
                               d.uploaded_at
                          FROM projects.project_documents d
                          JOIN auth.users uploader ON uploader.id = d.uploaded_by
                         WHERE d.project_id = :projectId
                         ORDER BY d.uploaded_at DESC
                        """,
                new MapSqlParameterSource("projectId", projectId),
                (rs, rowNum) -> new ProjectChatDocumentContext(
                        rs.getObject("id", UUID.class),
                        rs.getString("file_name"),
                        rs.getString("document_type"),
                        rs.getString("content_type"),
                        rs.getLong("file_size"),
                        rs.getString("file_url"),
                        rs.getObject("uploaded_by", UUID.class),
                        rs.getString("uploaded_by_name"),
                        instant(rs, "uploaded_at")
                )
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
