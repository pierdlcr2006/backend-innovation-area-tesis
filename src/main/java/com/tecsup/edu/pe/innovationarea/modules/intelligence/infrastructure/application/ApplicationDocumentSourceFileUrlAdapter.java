package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationSourceFileUrl;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationSourceFileUrlPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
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
public class ApplicationDocumentSourceFileUrlAdapter implements ApplicationSourceFileUrlPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ApplicationDocumentStorageProperties properties;
    private final ObjectStoragePort objectStorage;

    public ApplicationDocumentSourceFileUrlAdapter(NamedParameterJdbcTemplate jdbcTemplate, ApplicationDocumentStorageProperties properties, ObjectStoragePort objectStorage) {
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
        this.objectStorage = objectStorage;
    }

    @Override
    public Optional<ApplicationSourceFileUrl> resolve(UUID applicationId, UUID documentId, String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return Optional.empty();
        }
        if (!"s3".equalsIgnoreCase(properties.provider())) {
            return Optional.of(new ApplicationSourceFileUrl(fileUrl, null));
        }
        return location(applicationId, documentId, fileUrl)
                .map(location -> objectStorage.presignRead(new PresignReadObjectRequest(
                        location.bucket(),
                        location.objectKey(),
                        Duration.ofMinutes(properties.presignedUrlTtlMinutes())
                )))
                .map(value -> new ApplicationSourceFileUrl(value.url(), value.expiresAt()));
    }

    private Optional<S3Location> location(UUID applicationId, UUID documentId, String fileUrl) {
        Optional<S3Location> direct = parseS3Url(fileUrl);
        if (direct.isPresent()) {
            return direct;
        }
        return findDocument(applicationId, documentId)
                .map(document -> parseS3Url(document.fileUrl())
                        .orElseGet(() -> new S3Location(properties.bucket(), objectKey(applicationId.toString(), document.fileName()))));
    }

    private Optional<DocumentRow> findDocument(UUID applicationId, UUID documentId) {
        if (applicationId == null || documentId == null) {
            return Optional.empty();
        }
        var result = jdbcTemplate.query("""
                        SELECT file_name, file_url
                          FROM applications.application_documents
                         WHERE id = :documentId
                           AND application_id = :applicationId
                        """,
                new MapSqlParameterSource()
                        .addValue("documentId", documentId)
                        .addValue("applicationId", applicationId),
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

    private String objectKey(String applicationId, String storedFileName) {
        return trimSlashes(properties.keyPrefix()) + "/applications/" + applicationId + "/documents/" + storedFileName;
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
