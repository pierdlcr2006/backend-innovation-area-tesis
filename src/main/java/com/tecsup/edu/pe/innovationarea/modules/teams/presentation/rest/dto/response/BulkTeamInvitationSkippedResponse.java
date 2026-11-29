package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.util.UUID;

public record BulkTeamInvitationSkippedResponse(
        UUID userId,
        String reason
) {
}
