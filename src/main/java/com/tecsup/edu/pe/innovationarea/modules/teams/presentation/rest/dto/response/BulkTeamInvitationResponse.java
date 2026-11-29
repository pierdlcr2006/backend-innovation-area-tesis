package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.util.List;
import java.util.UUID;

public record BulkTeamInvitationResponse(
        UUID teamId,
        List<BulkTeamInvitationCreatedResponse> created,
        List<BulkTeamInvitationSkippedResponse> skipped
) {
}
