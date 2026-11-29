package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Sin {@code @Component}: se usa como estrategia interna de
 * {@link ConfiguredApplicationDocumentStorageAdapter}, que es el unico bean
 * de {@link ApplicationDocumentStoragePort} registrado.
 */
public class S3ApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private final ObjectStoragePort objectStorage;
    private final ApplicationDocumentStorageProperties properties;

    public S3ApplicationDocumentStorageAdapter(ObjectStoragePort objectStorage, ApplicationDocumentStorageProperties properties) {
        this.objectStorage = objectStorage;
        this.properties = properties;
    }

    @Override
    public byte[] read(java.util.UUID applicationId, String storedName) {
        String key = trimSlashes(properties.keyPrefix()) + "/applications/" + applicationId + "/documents/" + storedName;
        return objectStorage.read(new com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest(properties.bucket(), key)).content();
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        String storedFileName = UUID.randomUUID() + "-" + sanitize(request.originalFileName());
        String objectKey = trimSlashes(properties.keyPrefix()) + "/applications/" + request.applicationId() + "/documents/" + storedFileName;
        try (InputStream content = request.content()) {
            var stored = objectStorage.store(new StoreObjectRequest(properties.bucket(), objectKey, request.contentType(),
                    request.size(), content));
            return new ApplicationDocumentStorageResult(storedFileName, stored.url(), stored.contentType(), stored.contentLength());
        } catch (IOException exception) {
            throw new BusinessException("APPLICATION_DOCUMENT_READ_ERROR", "No se pudo leer el documento de la postulacion");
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
}
