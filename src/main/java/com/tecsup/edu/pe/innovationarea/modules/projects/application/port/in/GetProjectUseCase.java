package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

import java.util.UUID;

public interface GetProjectUseCase {

    ProjectResult getById(UUID projectId);
}
