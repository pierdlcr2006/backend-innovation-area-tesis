package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record RespondTeamInvitationCommand(
        UUID invitationId,
        UUID actorId
) {
}
