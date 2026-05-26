package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidProjectScheduleException extends BusinessException {

    public InvalidProjectScheduleException(String message) {
        super("PROJECT_INVALID_SCHEDULE", message);
    }
}
