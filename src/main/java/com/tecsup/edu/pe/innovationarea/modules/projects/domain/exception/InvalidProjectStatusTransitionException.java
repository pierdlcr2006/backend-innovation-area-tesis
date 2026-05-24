package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidProjectStatusTransitionException extends BusinessException {

    public InvalidProjectStatusTransitionException(ProjectStatus current, ProjectStatus next) {
        super("PROJECT_INVALID_STATUS_TRANSITION", "Project cannot move from " + current + " to " + next);
    }
}
