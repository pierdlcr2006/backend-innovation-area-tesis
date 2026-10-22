package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface ProjectMessageAttachmentStoragePort {
    String store(UUID projectId, String fileName, String contentType, byte[] content);
    byte[] read(String storageKey);
    void delete(String storageKey);
}
