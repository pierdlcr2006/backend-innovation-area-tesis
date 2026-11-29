package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.Set;
import java.util.UUID;

public record UpdateTeamCommand(
        UUID teamId,
        String name,
        String description,
        String campusCode,
        Set<String> tags,
        UUID actorId
) {
}
