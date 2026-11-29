package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class ProjectStageNotFoundException extends ResourceNotFoundException {

    public ProjectStageNotFoundException(UUID stageId) {
        super("PROJECT_STAGE_NOT_FOUND", "Project stage was not found: " + stageId);
    }
}
