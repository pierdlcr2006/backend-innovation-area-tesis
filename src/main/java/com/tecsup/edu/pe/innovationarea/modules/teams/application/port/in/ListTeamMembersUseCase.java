package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberDetailsResult;

import java.util.List;
import java.util.UUID;

public interface ListTeamMembersUseCase {

    List<TeamMemberDetailsResult> list(UUID teamId);
}
