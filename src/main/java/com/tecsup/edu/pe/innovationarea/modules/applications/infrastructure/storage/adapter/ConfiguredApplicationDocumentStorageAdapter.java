package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import org.springframework.stereotype.Component;

/**
 * Unico bean de {@link ApplicationDocumentStoragePort}: selecciona exactamente
 * el proveedor configurado, sin cambiar de destino cuando falla una subida.
 */
@Component
public class ConfiguredApplicationDocumentStorageAdapter implements ApplicationDocumentStoragePort {

    private final S3ApplicationDocumentStorageAdapter s3Adapter;
    private final LocalApplicationDocumentStorageAdapter localAdapter;
    private final String provider;

    public ConfiguredApplicationDocumentStorageAdapter(ObjectStoragePort objectStorage, ApplicationDocumentStorageProperties properties) {
        this.s3Adapter = new S3ApplicationDocumentStorageAdapter(objectStorage, properties);
        this.localAdapter = new LocalApplicationDocumentStorageAdapter(properties);
        this.provider = properties.provider();
    }

    @Override
    public byte[] read(java.util.UUID applicationId, String storedName) {
        return switch (provider) {
            case "local" -> localAdapter.read(applicationId, storedName);
            case "s3" -> s3Adapter.read(applicationId, storedName);
            default -> throw new BusinessException("APPLICATION_DOCUMENT_STORAGE_PROVIDER_INVALID", "Proveedor de documentos inválido");
        };
    }

    @Override
    public ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request) {
        return switch (provider) {
            case "local" -> localAdapter.store(request);
            case "s3" -> s3Adapter.store(request);
            default -> throw new BusinessException("APPLICATION_DOCUMENT_STORAGE_PROVIDER_INVALID",
                    "El proveedor de documentos de postulacion debe ser local o s3");
        };
    }
}
