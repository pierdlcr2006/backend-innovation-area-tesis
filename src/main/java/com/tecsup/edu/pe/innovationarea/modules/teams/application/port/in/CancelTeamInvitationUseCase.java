package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CancelTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

public interface CancelTeamInvitationUseCase {
    TeamResult cancel(CancelTeamInvitationCommand command);
}
