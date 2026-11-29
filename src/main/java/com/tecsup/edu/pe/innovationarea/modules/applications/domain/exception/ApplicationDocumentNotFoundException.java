package com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class ApplicationDocumentNotFoundException extends ResourceNotFoundException {

    public ApplicationDocumentNotFoundException(UUID id) {
        super("APPLICATION_DOCUMENT_NOT_FOUND", "Application document not found: " + id);
    }
}
