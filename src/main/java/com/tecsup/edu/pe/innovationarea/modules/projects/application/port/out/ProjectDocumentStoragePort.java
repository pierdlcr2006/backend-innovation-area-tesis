package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface ProjectDocumentStoragePort {

    ProjectDocumentStorageResult store(ProjectDocumentStorageRequest request);

    byte[] read(UUID projectId, String fileName);

    void delete(ProjectDocumentStorageDeleteRequest request);
}
