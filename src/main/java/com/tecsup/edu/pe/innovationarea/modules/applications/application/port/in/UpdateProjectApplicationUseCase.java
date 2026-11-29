package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UpdateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

public interface UpdateProjectApplicationUseCase {

    ProjectApplicationResult update(UpdateProjectApplicationCommand command);
}
