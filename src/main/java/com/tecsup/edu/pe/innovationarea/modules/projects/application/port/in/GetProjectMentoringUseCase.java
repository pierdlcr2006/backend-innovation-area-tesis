package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectMentoringResult;

import java.util.UUID;

public interface GetProjectMentoringUseCase {

    ProjectMentoringResult get(UUID projectId);
}
