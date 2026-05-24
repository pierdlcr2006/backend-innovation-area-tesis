package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class ProjectDocumentNotFoundException extends ResourceNotFoundException {

    public ProjectDocumentNotFoundException(UUID documentId) {
        super("PROJECT_DOCUMENT_NOT_FOUND", "Project document was not found: " + documentId);
    }
}
