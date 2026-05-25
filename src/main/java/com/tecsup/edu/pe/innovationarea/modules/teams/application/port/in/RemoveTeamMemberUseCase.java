package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RemoveTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

public interface RemoveTeamMemberUseCase {
    TeamResult removeMember(RemoveTeamMemberCommand command);
}
