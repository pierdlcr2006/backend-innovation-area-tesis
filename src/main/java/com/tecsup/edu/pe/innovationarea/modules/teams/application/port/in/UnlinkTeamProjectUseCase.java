package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.LinkTeamProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

public interface UnlinkTeamProjectUseCase {
    TeamResult unlinkProject(LinkTeamProjectCommand command);
}
