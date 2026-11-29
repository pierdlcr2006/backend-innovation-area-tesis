package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Sin {@code @Component}: se usa como estrategia interna de
 * {@link ConfiguredApplicationDocumentStorageAdapter}, que es el unico bean
 * de {@link ApplicationDocumentStoragePort} registrado.
 */
public class LocalApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private final ApplicationDocumentStorageProperties properties;

    public LocalApplicationDocumentStorageAdapter(ApplicationDocumentStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public byte[] read(java.util.UUID applicationId, String storedName) {
        Path directory = Path.of(properties.rootPath()).toAbsolutePath().normalize().resolve(applicationId.toString());
        Path file = directory.resolve(storedName).normalize();
        if (!directory.equals(file.getParent()) || !Files.isRegularFile(file) || Files.isSymbolicLink(file)) {
            throw new com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException(
                    "APPLICATION_DOCUMENT_NOT_FOUND", "No se encontró el archivo adjunto");
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException exception) {
            throw new BusinessException("APPLICATION_DOCUMENT_READ_ERROR", "No se pudo leer el documento");
        }
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        try {
            String storedFileName = UUID.randomUUID() + "-" + sanitize(request.originalFileName());
            Path applicationDirectory = Path.of(properties.rootPath()).toAbsolutePath().normalize()
                    .resolve(request.applicationId().toString())
                    .normalize();
            Files.createDirectories(applicationDirectory);
            Path target = applicationDirectory.resolve(storedFileName).normalize();
            if (!target.startsWith(applicationDirectory)) {
                throw new BusinessException("APPLICATION_DOCUMENT_INVALID_PATH", "Application document path is not valid");
            }
            try (InputStream content = request.content()) {
                Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String fileUrl = properties.publicBaseUrl() + "/" + request.applicationId() + "/" + storedFileName;
            return new ApplicationDocumentStorageResult(storedFileName, fileUrl, request.contentType(), request.size());
        } catch (IOException exception) {
            throw new BusinessException("APPLICATION_DOCUMENT_STORAGE_ERROR", "Application document could not be stored");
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
