package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.BulkInviteTeamMembersCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationResult;

public interface BulkInviteTeamMembersUseCase {

    BulkTeamInvitationResult invite(BulkInviteTeamMembersCommand command);
}
