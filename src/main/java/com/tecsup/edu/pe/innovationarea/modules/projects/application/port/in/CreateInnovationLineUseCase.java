package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;

public interface CreateInnovationLineUseCase {
    InnovationLineResult create(CreateInnovationLineCommand command);
}
