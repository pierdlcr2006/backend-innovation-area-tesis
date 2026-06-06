package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.CreateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

public interface CreateProjectApplicationUseCase {

    ProjectApplicationResult create(CreateProjectApplicationCommand command);
}
