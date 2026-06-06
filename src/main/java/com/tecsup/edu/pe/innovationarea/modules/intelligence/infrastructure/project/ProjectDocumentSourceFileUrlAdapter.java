package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectSourceFileUrl;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectSourceFileUrlPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.PresignReadObjectRequest;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProjectDocumentSourceFileUrlAdapter implements ProjectSourceFileUrlPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ProjectDocumentStorageProperties properties;
    private final ObjectStoragePort objectStorage;

    public ProjectDocumentSourceFileUrlAdapter(NamedParameterJdbcTemplate jdbcTemplate, ProjectDocumentStorageProperties properties, ObjectStoragePort objectStorage) {
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
        this.objectStorage = objectStorage;
    }

    @Override
    public Optional<ProjectSourceFileUrl> resolve(UUID projectId, UUID documentId, String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return Optional.empty();
        }
        if (!"s3".equalsIgnoreCase(properties.provider())) {
            return Optional.of(new ProjectSourceFileUrl(fileUrl, null));
        }
        return location(projectId, documentId, fileUrl)
                .map(location -> objectStorage.presignRead(new PresignReadObjectRequest(
                        location.bucket(),
                        location.objectKey(),
                        Duration.ofMinutes(properties.presignedUrlTtlMinutes())
                )))
                .map(value -> new ProjectSourceFileUrl(value.url(), value.expiresAt()));
    }

    private Optional<S3Location> location(UUID projectId, UUID documentId, String fileUrl) {
        Optional<S3Location> direct = parseS3Url(fileUrl);
        if (direct.isPresent()) {
            return direct;
        }
        return findDocument(projectId, documentId)
                .map(document -> parseS3Url(document.fileUrl())
                        .orElseGet(() -> new S3Location(properties.bucket(), objectKey(projectId.toString(), document.fileName()))));
    }

    private Optional<DocumentRow> findDocument(UUID projectId, UUID documentId) {
        if (projectId == null || documentId == null) {
            return Optional.empty();
        }
        var result = jdbcTemplate.query("""
                        SELECT file_name, file_url
                          FROM projects.project_documents
                         WHERE id = :documentId
                           AND project_id = :projectId
                        """,
                new MapSqlParameterSource()
                        .addValue("documentId", documentId)
                        .addValue("projectId", projectId),
                (rs, rowNum) -> new DocumentRow(rs.getString("file_name"), rs.getString("file_url"))
        );
        return result.stream().findFirst();
    }

    private Optional<S3Location> parseS3Url(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith("s3://")) {
            return Optional.empty();
        }
        URI uri = URI.create(fileUrl);
        String bucket = uri.getHost();
        String key = uri.getPath() == null ? "" : uri.getPath().replaceFirst("^/+", "");
        if (bucket == null || bucket.isBlank() || key.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new S3Location(bucket, key));
    }

    private String objectKey(String projectId, String storedFileName) {
        return trimSlashes(properties.keyPrefix()) + "/projects/" + projectId + "/documents/" + storedFileName;
    }

    private static String trimSlashes(String value) {
        if (value == null || value.isBlank()) {
            return "innovation-area";
        }
        String trimmed = value.trim();
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isBlank() ? "innovation-area" : trimmed;
    }

    private record S3Location(String bucket, String objectKey) {
    }

    private record DocumentRow(String fileName, String fileUrl) {
    }
}
