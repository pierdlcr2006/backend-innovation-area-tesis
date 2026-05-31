package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;

import java.util.List;
import java.util.UUID;

public interface ListTeamActivityUseCase {
    List<TeamActivityResult> listActivity(UUID teamId);
}
