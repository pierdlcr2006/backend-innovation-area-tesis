package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;

import java.util.List;
import java.util.UUID;

public interface TeamActivityQueryPort {

    List<TeamActivityResult> listByTeamId(UUID teamId);
}
