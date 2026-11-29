package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;

public interface UpdateInnovationLineUseCase {

    InnovationLineResult update(UpdateInnovationLineCommand command);
}
