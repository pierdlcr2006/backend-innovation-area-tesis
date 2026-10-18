package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.ApplicationTeamResult;

import java.util.UUID;

public interface CreateTeamFromApplicationUseCase {

    ApplicationTeamResult create(UUID applicationId, UUID actorId);
}
