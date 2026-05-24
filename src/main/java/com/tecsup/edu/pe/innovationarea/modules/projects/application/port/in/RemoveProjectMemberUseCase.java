package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;

public interface RemoveProjectMemberUseCase {

    ProjectResult removeMember(RemoveProjectMemberCommand command);
}
