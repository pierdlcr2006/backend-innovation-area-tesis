package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.DeleteProjectCommand;

public interface DeleteProjectUseCase {

    void delete(DeleteProjectCommand command);
}
