package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.util.UUID;

public record BulkTeamInvitationCreatedResponse(
        UUID userId,
        UUID invitationId,
        String role,
        String status
) {
}
