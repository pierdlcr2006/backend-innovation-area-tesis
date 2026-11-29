package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

import java.util.UUID;

public interface GetProjectApplicationUseCase {

    ProjectApplicationResult getById(UUID applicationId);
}
