package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface CreateProjectUseCase {

    ProjectResult create(CreateProjectCommand command);
}
