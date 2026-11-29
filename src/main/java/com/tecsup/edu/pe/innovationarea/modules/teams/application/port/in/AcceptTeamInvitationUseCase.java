package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RespondTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

public interface AcceptTeamInvitationUseCase {
    TeamResult accept(RespondTeamInvitationCommand command);
}
