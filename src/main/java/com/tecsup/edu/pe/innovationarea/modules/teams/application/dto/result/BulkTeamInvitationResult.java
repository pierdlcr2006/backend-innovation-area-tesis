package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.util.List;
import java.util.UUID;

public record BulkTeamInvitationResult(
        UUID teamId,
        List<BulkTeamInvitationCreatedResult> created,
        List<BulkTeamInvitationSkippedResult> skipped
) {
}
