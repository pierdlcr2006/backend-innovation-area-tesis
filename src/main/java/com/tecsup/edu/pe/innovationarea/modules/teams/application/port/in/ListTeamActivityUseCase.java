package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;

import java.util.List;
import java.util.UUID;

public interface ListTeamActivityUseCase {
    List<TeamActivityResult> listActivity(UUID teamId, UUID actorId, boolean canReadAll);

    PagedResult<TeamActivityResult> search(UUID teamId, UUID actorId, boolean canReadAll,
                                           UUID memberId, String type, int page, int size);
}
