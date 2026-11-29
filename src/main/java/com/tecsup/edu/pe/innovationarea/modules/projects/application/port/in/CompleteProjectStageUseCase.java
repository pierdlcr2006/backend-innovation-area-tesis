package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CompleteProjectStageCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface CompleteProjectStageUseCase {

    ProjectResult completeStage(CompleteProjectStageCommand command);
}
