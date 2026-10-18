package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationDetailsResult;

import java.util.List;
import java.util.UUID;

public interface ListTeamInvitationsUseCase {

    List<TeamInvitationDetailsResult> list(UUID teamId, UUID actorId);
}
