package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unico bean de {@link ApplicationDocumentStoragePort}: intenta S3 primero y,
 * si falla (credenciales invalidas, bucket inexistente, sin red, etc.), cae
 * automaticamente a almacenamiento local en disco para no bloquear la subida.
 * El contenido se buferiza una sola vez porque el InputStream de origen solo
 * puede leerse una vez y ambos intentos lo necesitan.
 */
@Component
public class FallbackApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private static final Logger LOGGER = LoggerFactory.getLogger(FallbackApplicationDocumentStorageAdapter.class);

    private final S3ApplicationDocumentStorageAdapter s3Adapter;
    private final LocalApplicationDocumentStorageAdapter localAdapter;

    public FallbackApplicationDocumentStorageAdapter(ObjectStoragePort objectStorage, ApplicationDocumentStorageProperties properties) {
        this.s3Adapter = new S3ApplicationDocumentStorageAdapter(objectStorage, properties);
        this.localAdapter = new LocalApplicationDocumentStorageAdapter(properties);
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        byte[] content = readAllBytes(request.content());
        try {
            return s3Adapter.store(withContent(request, content));
        } catch (RuntimeException exception) {
            LOGGER.warn("S3 upload failed for application document (applicationId={}), falling back to local storage",
                    request.applicationId(), exception);
            return localAdapter.store(withContent(request, content));
        }
    }

    private static ApplicationDocumentStorageRequest withContent(ApplicationDocumentStorageRequest request, byte[] content) {
        return new ApplicationDocumentStorageRequest(request.applicationId(), request.originalFileName(),
                request.contentType(), request.size(), new ByteArrayInputStream(content));
    }

    private static byte[] readAllBytes(InputStream input) {
        try (InputStream stream = input) {
            return stream.readAllBytes();
        } catch (IOException exception) {
            throw new BusinessException("APPLICATION_DOCUMENT_READ_ERROR", "Application document could not be read");
        }
    }
}
