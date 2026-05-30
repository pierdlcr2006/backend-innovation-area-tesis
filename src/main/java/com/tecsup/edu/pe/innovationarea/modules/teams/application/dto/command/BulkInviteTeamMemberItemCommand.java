package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.UUID;

public record BulkInviteTeamMemberItemCommand(
        UUID userId,
        String role
) {
}
