package com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class ProjectApplicationNotFoundException extends ResourceNotFoundException {

    public ProjectApplicationNotFoundException(UUID id) {
        super("APPLICATION_NOT_FOUND", "Project application not found: " + id);
    }
}
