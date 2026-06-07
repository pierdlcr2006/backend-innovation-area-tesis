package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeSourcePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeSource;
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
public class JdbcApplicationKnowledgeSourceAdapter implements ApplicationKnowledgeSourcePort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcApplicationKnowledgeSourceAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ApplicationKnowledgeSource> collectApplicationKnowledge(UUID applicationId) {
        List<ApplicationKnowledgeSource> sources = new ArrayList<>();
        sources.addAll(applicationProfile(applicationId));
        sources.addAll(documents(applicationId));
        sources.addAll(members(applicationId));
        return sources;
    }

    private List<ApplicationKnowledgeSource> applicationProfile(UUID applicationId) {
        return jdbcTemplate.query("""
                        SELECT app.id,
                               app.title,
                               app.problem,
                               app.solution,
                               app.expected_impact,
                               app.origin_type,
                               app.status,
                               app.event_edition_id,
                               app.call_id,
                               app.challenge_id,
                               app.innovation_line_code,
                               app.campus_code,
                               app.career_code,
                               app.applicant_user_id,
                               applicant.full_name AS applicant_name,
                               app.teacher_referrer_user_id,
                               teacher.full_name AS teacher_name,
                               app.submitted_at,
                               app.created_at,
                               il.name AS innovation_line_name,
                               il.description AS innovation_line_description
                          FROM applications.project_applications app
                          JOIN auth.users applicant ON applicant.id = app.applicant_user_id
                     LEFT JOIN auth.users teacher ON teacher.id = app.teacher_referrer_user_id
                     LEFT JOIN projects.innovation_lines il ON il.code = app.innovation_line_code
                         WHERE app.id = :applicationId
                        """,
                params(applicationId),
                (rs, rowNum) -> new ApplicationKnowledgeSource(
                        rs.getObject("id", UUID.class),
                        rs.getString("title"),
                        KnowledgeSourceType.APPLICATION_PROFILE,
                        null,
                        "Application profile",
                        """
                                Application profile.
                                Title: %s
                                Problem: %s
                                Solution: %s
                                Expected impact: %s
                                Origin type: %s
                                Status: %s
                                Campus: %s
                                Career: %s
                                Innovation line code: %s
                                Innovation line name: %s
                                Innovation line description: %s
                                Applicant: %s
                                Teacher referrer: %s
                                Submitted at: %s
                                """.formatted(
                                rs.getString("title"),
                                nullToText(rs.getString("problem")),
                                rs.getString("solution"),
                                nullToText(rs.getString("expected_impact")),
                                rs.getString("origin_type"),
                                rs.getString("status"),
                                rs.getString("campus_code"),
                                nullToText(rs.getString("career_code")),
                                nullToText(rs.getString("innovation_line_code")),
                                nullToText(rs.getString("innovation_line_name")),
                                nullToText(rs.getString("innovation_line_description")),
                                rs.getString("applicant_name"),
                                nullToText(rs.getString("teacher_name")),
                                instant(rs, "submitted_at")
                        ),
                        Map.of(
                                "originType", rs.getString("origin_type"),
                                "eventEditionId", text(rs.getObject("event_edition_id", UUID.class)),
                                "callId", text(rs.getObject("call_id", UUID.class)),
                                "challengeId", text(rs.getObject("challenge_id", UUID.class))
                        ),
                        rs.getObject("applicant_user_id", UUID.class),
                        rs.getString("applicant_name"),
                        instant(rs, "submitted_at"),
                        null,
                        null,
                        null,
                        rs.getObject("applicant_user_id", UUID.class),
                        rs.getString("status"),
                        rs.getString("campus_code"),
                        rs.getString("innovation_line_code"),
                        null
                )
        );
    }

    private List<ApplicationKnowledgeSource> documents(UUID applicationId) {
        return jdbcTemplate.query("""
                        SELECT app.id AS application_id, app.title AS application_title, app.status, app.campus_code, app.innovation_line_code,
                               app.applicant_user_id,
                               d.id, d.file_name, d.file_url, d.content_type, d.file_size, d.document_type, d.uploaded_by, d.uploaded_at,
                               uploader.full_name AS uploader_name
                          FROM applications.application_documents d
                          JOIN applications.project_applications app ON app.id = d.application_id
                          JOIN auth.users uploader ON uploader.id = d.uploaded_by
                         WHERE d.application_id = :applicationId
                         ORDER BY d.uploaded_at DESC
                        """,
                params(applicationId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.APPLICATION_DOCUMENT,
                        rs.getObject("id", UUID.class),
                        rs.getString("file_name"),
                        """
                                Application document metadata.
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

    private List<ApplicationKnowledgeSource> members(UUID applicationId) {
        return jdbcTemplate.query("""
                        SELECT app.id AS application_id, app.title AS application_title, app.status, app.campus_code, app.innovation_line_code,
                               app.applicant_user_id,
                               member.id, member.user_id, member.created_at,
                               u.full_name, u.email, u.user_type, u.campus_code AS user_campus_code,
                               u.career_code AS user_career_code, u.area_code AS user_area_code,
                               u.dni, u.phone
                          FROM applications.application_members member
                          JOIN applications.project_applications app ON app.id = member.application_id
                          JOIN auth.users u ON u.id = member.user_id
                         WHERE member.application_id = :applicationId
                         ORDER BY member.created_at ASC
                        """,
                params(applicationId),
                (rs, rowNum) -> source(
                        rs,
                        KnowledgeSourceType.APPLICATION_MEMBER,
                        rs.getObject("id", UUID.class),
                        "Team member: " + rs.getString("full_name"),
                        """
                                Application member.
                                Name: %s
                                Email: %s
                                User type: %s
                                DNI: %s
                                Phone: %s
                                Campus: %s
                                Career: %s
                                Area: %s
                                Added at: %s
                                """.formatted(
                                rs.getString("full_name"),
                                rs.getString("email"),
                                rs.getString("user_type"),
                                nullToText(rs.getString("dni")),
                                nullToText(rs.getString("phone")),
                                nullToText(rs.getString("user_campus_code")),
                                nullToText(rs.getString("user_career_code")),
                                nullToText(rs.getString("user_area_code")),
                                instant(rs, "created_at")
                        ),
                        Map.of("userType", nullToText(rs.getString("user_type"))),
                        rs.getObject("user_id", UUID.class),
                        rs.getString("full_name"),
                        instant(rs, "created_at")
                )
        );
    }

    private ApplicationKnowledgeSource source(ResultSet rs, KnowledgeSourceType type, UUID sourceId, String sourceName, String content, Map<String, Object> metadata, UUID submittedBy, String submittedByName, Instant submittedAt) throws SQLException {
        return new ApplicationKnowledgeSource(
                rs.getObject("application_id", UUID.class),
                rs.getString("application_title"),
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
                rs.getObject("applicant_user_id", UUID.class),
                rs.getString("status"),
                rs.getString("campus_code"),
                rs.getString("innovation_line_code"),
                null
        );
    }

    private MapSqlParameterSource params(UUID applicationId) {
        return new MapSqlParameterSource("applicationId", applicationId);
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static String nullToText(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }

    private static String text(UUID value) {
        return value == null ? "N/A" : value.toString();
    }
}
