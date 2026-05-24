package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class ProjectAccessDeniedException extends BusinessException {

    public ProjectAccessDeniedException(String message) {
        super("PROJECT_ACCESS_DENIED", message);
    }
}
