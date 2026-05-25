package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamParticipationResult;

import java.util.List;
import java.util.UUID;

public interface ListTeamActivityUseCase {
    List<TeamParticipationResult> listActivity(UUID teamId);
}
