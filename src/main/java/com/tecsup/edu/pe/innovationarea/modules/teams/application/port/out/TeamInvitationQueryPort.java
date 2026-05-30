package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationDetailsResult;

import java.util.List;
import java.util.UUID;

public interface TeamInvitationQueryPort {

    List<TeamInvitationDetailsResult> listByTeamId(UUID teamId);
}
