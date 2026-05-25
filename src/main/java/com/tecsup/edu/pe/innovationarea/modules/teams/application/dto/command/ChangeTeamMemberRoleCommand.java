package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record ChangeTeamMemberRoleCommand(
        UUID teamId,
        UUID userId,
        String role,
        UUID actorId
) {
}
