package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface EvaluateProjectUseCase {

    ProjectResult evaluate(EvaluateProjectCommand command);
}
