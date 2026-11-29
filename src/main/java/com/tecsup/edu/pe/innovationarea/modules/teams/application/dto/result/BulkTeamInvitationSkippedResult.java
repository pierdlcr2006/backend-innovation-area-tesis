package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.util.UUID;

public record BulkTeamInvitationSkippedResult(
        UUID userId,
        String reason
) {
}
