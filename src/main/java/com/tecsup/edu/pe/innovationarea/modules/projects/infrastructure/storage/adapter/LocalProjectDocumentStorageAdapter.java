package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageDeleteRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "projects.documents.storage", name = "provider", havingValue = "local", matchIfMissing = true)
public class LocalProjectDocumentStorageAdapter implements ProjectDocumentStoragePort {

    private final ProjectDocumentStorageProperties properties;

    public LocalProjectDocumentStorageAdapter(ProjectDocumentStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public ProjectDocumentStorageResult store(ProjectDocumentStorageRequest request) {
        try {
            String safeFileName = UUID.randomUUID() + "-" + sanitize(request.originalFileName());
            Path projectDirectory = Path.of(properties.rootPath()).toAbsolutePath().normalize()
                    .resolve(request.projectId().toString())
                    .normalize();
            Files.createDirectories(projectDirectory);
            Path target = projectDirectory.resolve(safeFileName).normalize();
            if (!target.startsWith(projectDirectory)) {
                throw new BusinessException("PROJECT_DOCUMENT_INVALID_PATH", "Project document path is not valid");
            }
            try (InputStream content = request.content()) {
                Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String fileUrl = properties.publicBaseUrl() + "/" + request.projectId() + "/" + safeFileName;
            return new ProjectDocumentStorageResult(safeFileName, fileUrl, request.contentType(), request.size());
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_DOCUMENT_STORAGE_ERROR", "Project document could not be stored");
        }
    }

    @Override
    public void delete(ProjectDocumentStorageDeleteRequest request) {
        try {
            Path projectDirectory = Path.of(properties.rootPath()).toAbsolutePath().normalize()
                    .resolve(request.projectId().toString())
                    .normalize();
            Path target = projectDirectory.resolve(sanitize(request.fileName())).normalize();
            if (!target.startsWith(projectDirectory)) {
                throw new BusinessException("PROJECT_DOCUMENT_INVALID_PATH", "Project document path is not valid");
            }
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_DOCUMENT_DELETE_ERROR", "Project document could not be deleted from local storage");
        }
    }

    private static String sanitize(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "document";
        }
        String onlyName = Path.of(fileName).getFileName().toString();
        String sanitized = onlyName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "document" : sanitized;
    }
}
