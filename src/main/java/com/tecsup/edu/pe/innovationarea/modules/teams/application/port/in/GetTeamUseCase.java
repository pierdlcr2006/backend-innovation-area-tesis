package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;

import java.util.UUID;

public interface GetTeamUseCase {
    TeamResult getById(UUID teamId);
}
