package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record InviteTeamMemberCommand(
        UUID teamId,
        UUID invitedUserId,
        String role,
        String message,
        int expiresInDays,
        UUID actorId
) {
}
