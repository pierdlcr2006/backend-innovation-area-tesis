package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageAttachmentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.DeleteObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "projects.documents.storage", name = "provider", havingValue = "s3")
public class S3ProjectMessageAttachmentStorageAdapter implements ProjectMessageAttachmentStoragePort {
    private final ObjectStoragePort objects;
    private final ProjectDocumentStorageProperties properties;

    public S3ProjectMessageAttachmentStorageAdapter(ObjectStoragePort objects, ProjectDocumentStorageProperties properties) {
        this.objects = objects;
        this.properties = properties;
    }

    @Override
    public String store(UUID projectId, String fileName, String contentType, byte[] content) {
        String key = properties.keyPrefix() + "/projects/" + projectId + "/messages/"
                + UUID.randomUUID() + "-" + fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        objects.store(new StoreObjectRequest(properties.bucket(), key, contentType, content.length,
                new ByteArrayInputStream(content)));
        return key;
    }

    @Override
    public byte[] read(String storageKey) {
        return objects.read(new ReadObjectRequest(properties.bucket(), storageKey)).content();
    }

    @Override
    public void delete(String storageKey) {
        objects.delete(new DeleteObjectRequest(properties.bucket(), storageKey));
    }
}
