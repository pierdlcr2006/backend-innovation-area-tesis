package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface AddProjectMemberUseCase {

    ProjectResult addMember(AddProjectMemberCommand command);
}
