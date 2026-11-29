package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatDocumentContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatScopePort;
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
public class JdbcApplicationChatScopeAdapter implements ApplicationChatScopePort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcApplicationChatScopeAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsApplication(UUID applicationId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                        SELECT EXISTS (
                            SELECT 1
                              FROM applications.project_applications
                             WHERE id = :applicationId
                        )
                        """,
                new MapSqlParameterSource("applicationId", applicationId),
                Boolean.class
        );
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Optional<ApplicationChatContext> findContextByApplicationId(UUID applicationId) {
        var result = jdbcTemplate.query("""
                        SELECT app.id,
                               app.title,
                               app.problem,
                               app.solution,
                               app.expected_impact,
                               app.status,
                               app.campus_code,
                               app.career_code,
                               app.innovation_line_code,
                               il.name AS innovation_line_name,
                               il.description AS innovation_line_description
                          FROM applications.project_applications app
                     LEFT JOIN projects.innovation_lines il ON il.code = app.innovation_line_code
                         WHERE app.id = :applicationId
                        """,
                new MapSqlParameterSource("applicationId", applicationId),
                (rs, rowNum) -> new ApplicationChatContext(
                        rs.getObject("id", UUID.class),
                        rs.getString("title"),
                        rs.getString("problem"),
                        rs.getString("solution") + "\n\nExpected impact: " + nullToText(rs.getString("expected_impact")),
                        rs.getString("status"),
                        rs.getString("campus_code"),
                        rs.getString("career_code"),
                        rs.getString("innovation_line_code"),
                        rs.getString("innovation_line_name"),
                        rs.getString("innovation_line_description"),
                        documents(applicationId)
                )
        );
        return result.stream().findFirst();
    }

    private List<ApplicationChatDocumentContext> documents(UUID applicationId) {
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
                          FROM applications.application_documents d
                          JOIN auth.users uploader ON uploader.id = d.uploaded_by
                         WHERE d.application_id = :applicationId
                         ORDER BY d.uploaded_at DESC
                        """,
                new MapSqlParameterSource("applicationId", applicationId),
                (rs, rowNum) -> new ApplicationChatDocumentContext(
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

    private static String nullToText(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
