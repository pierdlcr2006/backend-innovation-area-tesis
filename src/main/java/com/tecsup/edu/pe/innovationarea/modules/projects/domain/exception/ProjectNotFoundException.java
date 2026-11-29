package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class ProjectNotFoundException extends ResourceNotFoundException {

    public ProjectNotFoundException(UUID id) {
        super("PROJECT_NOT_FOUND", "Project was not found: " + id);
    }
}
