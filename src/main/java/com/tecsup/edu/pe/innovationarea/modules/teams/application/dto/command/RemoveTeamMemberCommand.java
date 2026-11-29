package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record RemoveTeamMemberCommand(
        UUID teamId,
        UUID userId,
        UUID actorId
) {
}
