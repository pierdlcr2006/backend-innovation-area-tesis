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
 * Unico bean de {@link ApplicationDocumentStoragePort}: usa directamente el
 * disco cuando el proveedor es local. Con S3, conserva el respaldo local si
 * falla la subida. Solo se buferiza el contenido cuando ambos destinos pueden
 * necesitar el mismo InputStream.
 */
@Component
public class FallbackApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private static final Logger LOGGER = LoggerFactory.getLogger(FallbackApplicationDocumentStorageAdapter.class);

    private final S3ApplicationDocumentStorageAdapter s3Adapter;
    private final LocalApplicationDocumentStorageAdapter localAdapter;
    private final String provider;

    public FallbackApplicationDocumentStorageAdapter(ObjectStoragePort objectStorage, ApplicationDocumentStorageProperties properties) {
        this.s3Adapter = new S3ApplicationDocumentStorageAdapter(objectStorage, properties);
        this.localAdapter = new LocalApplicationDocumentStorageAdapter(properties);
        this.provider = properties.provider();
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        if ("local".equals(provider)) {
            return localAdapter.store(request);
        }
        if (!"s3".equals(provider)) {
            throw new BusinessException("APPLICATION_DOCUMENT_STORAGE_PROVIDER_INVALID",
                    "El proveedor de documentos de postulacion debe ser local o s3");
        }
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
