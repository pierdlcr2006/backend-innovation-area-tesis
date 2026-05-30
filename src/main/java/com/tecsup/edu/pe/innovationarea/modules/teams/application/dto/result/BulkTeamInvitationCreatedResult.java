package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.util.UUID;

public record BulkTeamInvitationCreatedResult(
        UUID userId,
        UUID invitationId,
        String role,
        String status
) {
}
