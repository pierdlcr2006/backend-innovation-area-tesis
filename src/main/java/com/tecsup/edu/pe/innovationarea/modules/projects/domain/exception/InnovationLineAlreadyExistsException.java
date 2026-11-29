package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InnovationLineAlreadyExistsException extends BusinessException {

    public InnovationLineAlreadyExistsException(String code) {
        super("PROJECT_INNOVATION_LINE_ALREADY_EXISTS", "Innovation line already exists: " + code);
    }
}
