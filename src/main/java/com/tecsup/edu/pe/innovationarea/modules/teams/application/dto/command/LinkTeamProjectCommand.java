package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record LinkTeamProjectCommand(
        UUID teamId,
        UUID projectId,
        UUID actorId
) {
}
