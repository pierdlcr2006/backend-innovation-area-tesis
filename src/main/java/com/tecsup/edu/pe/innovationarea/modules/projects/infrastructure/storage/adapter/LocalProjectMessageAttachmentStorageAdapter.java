package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageAttachmentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "projects.documents.storage", name = "provider", havingValue = "local", matchIfMissing = true)
public class LocalProjectMessageAttachmentStorageAdapter implements ProjectMessageAttachmentStoragePort {
    private final Path root;

    public LocalProjectMessageAttachmentStorageAdapter(ProjectDocumentStorageProperties properties) {
        this.root = Path.of(properties.rootPath()).toAbsolutePath().normalize().resolveSibling("project-messages");
    }

    @Override
    public String store(UUID projectId, String fileName, String contentType, byte[] content) {
        String key = projectId + "/" + UUID.randomUUID() + "-" + fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        try {
            Path target = target(key);
            Files.createDirectories(target.getParent());
            Files.write(target, content, StandardOpenOption.CREATE_NEW);
            return key;
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_MESSAGE_STORAGE_ERROR", "No se pudo guardar el adjunto del mensaje");
        }
    }

    @Override
    public byte[] read(String storageKey) {
        try {
            return Files.readAllBytes(target(storageKey));
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_MESSAGE_STORAGE_ERROR", "No se pudo leer el adjunto del mensaje");
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(target(storageKey));
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_MESSAGE_STORAGE_ERROR", "No se pudo limpiar el adjunto del mensaje");
        }
    }

    private Path target(String key) {
        if (key == null || !key.matches("[0-9a-fA-F-]{36}/[a-zA-Z0-9._-]+")) {
            throw new BusinessException("PROJECT_MESSAGE_STORAGE_KEY_INVALID", "La referencia del adjunto no es válida");
        }
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw new BusinessException("PROJECT_MESSAGE_STORAGE_KEY_INVALID", "La referencia del adjunto no es válida");
        }
        return path;
    }
}
