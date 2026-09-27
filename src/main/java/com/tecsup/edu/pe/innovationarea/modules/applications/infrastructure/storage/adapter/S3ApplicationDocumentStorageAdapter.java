package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;

import java.nio.file.Path;
import java.util.UUID;

/**
 * Sin {@code @Component}: se usa como estrategia interna de
 * {@link FallbackApplicationDocumentStorageAdapter}, que es el único bean
 * de {@link ApplicationDocumentStoragePort} registrado (intenta S3 y cae a
 * almacenamiento local si falla).
 */
public class S3ApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private final ObjectStoragePort objectStorage;
    private final ApplicationDocumentStorageProperties properties;

    public S3ApplicationDocumentStorageAdapter(ObjectStoragePort objectStorage, ApplicationDocumentStorageProperties properties) {
        this.objectStorage = objectStorage;
        this.properties = properties;
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        String storedFileName = UUID.randomUUID() + "-" + sanitize(request.originalFileName());
        String objectKey = trimSlashes(properties.keyPrefix()) + "/applications/" + request.applicationId() + "/documents/" + storedFileName;
        var stored = objectStorage.store(new StoreObjectRequest(properties.bucket(), objectKey, request.contentType(),
                request.size(), request.content()));
        return new ApplicationDocumentStorageResult(storedFileName, stored.url(), stored.contentType(), stored.contentLength());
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
