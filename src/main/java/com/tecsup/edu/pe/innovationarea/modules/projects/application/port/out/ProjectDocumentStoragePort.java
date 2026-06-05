package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

public interface ProjectDocumentStoragePort {

    ProjectDocumentStorageResult store(ProjectDocumentStorageRequest request);

    void delete(ProjectDocumentStorageDeleteRequest request);
}
