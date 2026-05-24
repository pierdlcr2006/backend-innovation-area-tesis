package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

public class InnovationLineNotFoundException extends ResourceNotFoundException {

    public InnovationLineNotFoundException(String code) {
        super("PROJECT_INNOVATION_LINE_NOT_FOUND", "Innovation line was not found: " + code);
    }
}
