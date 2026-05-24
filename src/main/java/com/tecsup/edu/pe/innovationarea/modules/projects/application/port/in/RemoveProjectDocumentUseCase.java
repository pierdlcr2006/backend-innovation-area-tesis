package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface RemoveProjectDocumentUseCase {

    ProjectResult removeDocument(RemoveProjectDocumentCommand command);
}
