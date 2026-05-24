package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface AssignProjectMentorUseCase {

    ProjectResult assignMentor(AssignProjectMentorCommand command);
}
