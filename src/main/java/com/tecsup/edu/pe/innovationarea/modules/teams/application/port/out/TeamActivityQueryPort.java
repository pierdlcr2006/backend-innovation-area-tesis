package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;

import java.util.List;
import java.util.UUID;

public interface TeamActivityQueryPort {

    List<TeamActivityResult> listByTeamId(UUID teamId);

    PagedResult<TeamActivityResult> search(UUID teamId, UUID memberId, String type, int page, int size);
}
