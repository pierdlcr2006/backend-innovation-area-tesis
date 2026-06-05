package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatMedia;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfDocument;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeSource;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class JdbcProjectPdfDocumentContentAdapter implements ProjectPdfDocumentContentPort {

    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ProjectDocumentStorageProperties storageProperties;
    private final ObjectStoragePort objectStorage;

    public JdbcProjectPdfDocumentContentAdapter(NamedParameterJdbcTemplate jdbcTemplate, ProjectDocumentStorageProperties storageProperties, ObjectStoragePort objectStorage) {
        this.jdbcTemplate = jdbcTemplate;
        this.storageProperties = storageProperties;
        this.objectStorage = objectStorage;
    }

    @Override
    public List<ProjectPdfDocument> findProjectPdfs(UUID projectId) {
        return pdfRows("""
                        WHERE d.project_id = :projectId
                          AND p.deleted = FALSE
                          AND (LOWER(COALESCE(d.content_type, '')) = 'application/pdf' OR LOWER(d.file_name) LIKE '%.pdf')
                        ORDER BY d.uploaded_at DESC
                        """,
                new MapSqlParameterSource("projectId", projectId)
        ).stream().map(this::toProjectPdfDocument).toList();
    }

    @Override
    public List<ProjectChatMedia> findChatMediaByDocumentIds(List<UUID> documentIds) {
        if (documentIds == null || documentIds.isEmpty()) {
            return List.of();
        }
        return pdfRows("""
                        WHERE d.id IN (:documentIds)
                          AND p.deleted = FALSE
                          AND (LOWER(COALESCE(d.content_type, '')) = 'application/pdf' OR LOWER(d.file_name) LIKE '%.pdf')
                        ORDER BY d.uploaded_at DESC
                        """,
                new MapSqlParameterSource("documentIds", documentIds)
        ).stream()
                .map(row -> new ProjectChatMedia(row.fileName(), contentType(row.contentType()), readContent(row)))
                .toList();
    }

    private List<PdfDocumentRow> pdfRows(String whereClause, MapSqlParameterSource params) {
        return jdbcTemplate.query("""
                        SELECT p.id AS project_id,
                               p.name AS project_name,
                               p.status,
                               p.campus_code,
                               p.created_by,
                               il.code AS innovation_line_code,
                               owner.full_name AS owner_name,
                               d.id AS document_id,
                               d.file_name,
                               d.file_url,
                               d.content_type,
                               d.file_size,
                               d.document_type,
                               d.uploaded_by,
                               d.uploaded_at,
                               uploader.full_name AS uploader_name
                          FROM projects.project_documents d
                          JOIN projects.projects p ON p.id = d.project_id
                          JOIN projects.innovation_lines il ON il.id = p.innovation_line_id
                          JOIN auth.users owner ON owner.id = p.created_by
                          JOIN auth.users uploader ON uploader.id = d.uploaded_by
                        """ + whereClause,
                params,
                (rs, rowNum) -> mapRow(rs)
        );
    }

    private ProjectPdfDocument toProjectPdfDocument(PdfDocumentRow row) {
        return new ProjectPdfDocument(source(row), contentType(row.contentType()), readContent(row));
    }

    private ProjectKnowledgeSource source(PdfDocumentRow row) {
        return new ProjectKnowledgeSource(
                row.projectId(),
                row.projectName(),
                KnowledgeSourceType.PROJECT_DOCUMENT_PDF,
                row.documentId(),
                row.fileName(),
                """
                        PDF document embedded directly with Gemini Embedding 2.
                        The original PDF is attached to chat generation when this source is retrieved.
                        File name: %s
                        Document type: %s
                        File URL: %s
                        Uploaded by: %s
                        Uploaded at: %s
                        """.formatted(row.fileName(), row.documentType(), row.fileUrl(), row.uploaderName(), row.uploadedAt()),
                metadata(row),
                row.uploadedBy(),
                row.uploaderName(),
                row.uploadedAt(),
                row.uploadedBy(),
                row.uploaderName(),
                row.uploadedAt(),
                row.createdBy(),
                row.status(),
                row.campusCode(),
                row.innovationLineCode(),
                null
        );
    }

    private byte[] readContent(PdfDocumentRow row) {
        if ("s3".equalsIgnoreCase(storageProperties.provider())) {
            var stored = objectStorage.read(new ReadObjectRequest(storageProperties.bucket(), objectKey(row.projectId().toString(), row.fileName())));
            return stored.content();
        }
        try {
            Path projectDirectory = Path.of(storageProperties.rootPath()).toAbsolutePath().normalize()
                    .resolve(row.projectId().toString())
                    .normalize();
            Path target = projectDirectory.resolve(row.fileName()).normalize();
            if (!target.startsWith(projectDirectory)) {
                throw new BusinessException("AI_PDF_DOCUMENT_INVALID_PATH", "Project PDF document path is not valid");
            }
            return Files.readAllBytes(target);
        } catch (IOException exception) {
            throw new BusinessException("AI_PDF_DOCUMENT_READ_ERROR", "Project PDF document could not be read");
        }
    }

    private String objectKey(String projectId, String storedFileName) {
        return storageProperties.keyPrefix() + "/projects/" + projectId + "/documents/" + storedFileName;
    }

    private PdfDocumentRow mapRow(ResultSet rs) throws SQLException {
        return new PdfDocumentRow(
                rs.getObject("project_id", UUID.class),
                rs.getString("project_name"),
                rs.getString("status"),
                rs.getString("campus_code"),
                rs.getObject("created_by", UUID.class),
                rs.getString("innovation_line_code"),
                rs.getString("owner_name"),
                rs.getObject("document_id", UUID.class),
                rs.getString("file_name"),
                rs.getString("file_url"),
                rs.getString("content_type"),
                rs.getLong("file_size"),
                rs.getString("document_type"),
                rs.getObject("uploaded_by", UUID.class),
                instant(rs, "uploaded_at"),
                rs.getString("uploader_name")
        );
    }

    private Map<String, Object> metadata(PdfDocumentRow row) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("fileUrl", row.fileUrl());
        metadata.put("fileSize", row.fileSize());
        metadata.put("documentType", row.documentType());
        metadata.put("storageProvider", storageProperties.provider());
        metadata.put("embeddedAs", "pdf-multimodal");
        return metadata;
    }

    private static String contentType(String value) {
        return value == null || value.isBlank() ? PDF_CONTENT_TYPE : value.trim();
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private record PdfDocumentRow(
            UUID projectId,
            String projectName,
            String status,
            String campusCode,
            UUID createdBy,
            String innovationLineCode,
            String ownerName,
            UUID documentId,
            String fileName,
            String fileUrl,
            String contentType,
            long fileSize,
            String documentType,
            UUID uploadedBy,
            Instant uploadedAt,
            String uploaderName
    ) {
    }
}
