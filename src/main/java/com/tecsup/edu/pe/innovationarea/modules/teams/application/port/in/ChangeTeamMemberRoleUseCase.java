package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.ChangeTeamMemberRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

public interface ChangeTeamMemberRoleUseCase {
    TeamResult changeRole(ChangeTeamMemberRoleCommand command);
}
