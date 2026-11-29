package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberDetailsResult;

import java.util.List;
import java.util.UUID;

public interface TeamMemberQueryPort {

    List<TeamMemberDetailsResult> listByTeamId(UUID teamId);
}
