package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ChangeProjectStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface ChangeProjectStatusUseCase {

    ProjectResult changeStatus(ChangeProjectStatusCommand command);
}
