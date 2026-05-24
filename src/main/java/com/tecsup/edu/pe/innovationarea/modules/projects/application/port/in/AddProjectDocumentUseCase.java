package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface AddProjectDocumentUseCase {

    ProjectResult addDocument(AddProjectDocumentCommand command);
}
