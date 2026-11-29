package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageDeleteRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.DeleteObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.file.Path;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "projects.documents.storage", name = "provider", havingValue = "s3")
public class S3ProjectDocumentStorageAdapter implements ProjectDocumentStoragePort {

    private final ObjectStoragePort objectStorage;
    private final ProjectDocumentStorageProperties properties;

    public S3ProjectDocumentStorageAdapter(ObjectStoragePort objectStorage, ProjectDocumentStorageProperties properties) {
        this.objectStorage = objectStorage;
        this.properties = properties;
    }

    @Override
    public ProjectDocumentStorageResult store(ProjectDocumentStorageRequest request) {
        String storedFileName = UUID.randomUUID() + "-" + sanitize(request.originalFileName());
        String objectKey = objectKey(request.projectId().toString(), storedFileName);
        var stored = objectStorage.store(new StoreObjectRequest(
                properties.bucket(),
                objectKey,
                request.contentType(),
                request.size(),
                request.content()
        ));
        return new ProjectDocumentStorageResult(storedFileName, stored.url(), stored.contentType(), stored.contentLength());
    }

    @Override
    public byte[] read(UUID projectId, String fileName) {
        return objectStorage.read(new ReadObjectRequest(properties.bucket(),
                objectKey(projectId.toString(), sanitize(fileName)))).content();
    }

    @Override
    public void delete(ProjectDocumentStorageDeleteRequest request) {
        var location = location(request);
        objectStorage.delete(new DeleteObjectRequest(location.bucket(), location.objectKey()));
    }

    private S3Location location(ProjectDocumentStorageDeleteRequest request) {
        if (request.fileUrl() != null && request.fileUrl().startsWith("s3://")) {
            URI uri = URI.create(request.fileUrl());
            String key = uri.getPath() == null ? "" : uri.getPath().replaceFirst("^/+", "");
            if (uri.getHost() != null && !uri.getHost().isBlank() && !key.isBlank()) {
                return new S3Location(uri.getHost(), key);
            }
        }
        return new S3Location(properties.bucket(), objectKey(request.projectId().toString(), request.fileName()));
    }

    private String objectKey(String projectId, String storedFileName) {
        return trimSlashes(properties.keyPrefix()) + "/projects/" + projectId + "/documents/" + storedFileName;
    }

    private static String sanitize(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "document";
        }
        String onlyName = Path.of(fileName).getFileName().toString();
        String sanitized = onlyName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "document" : sanitized;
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
}
