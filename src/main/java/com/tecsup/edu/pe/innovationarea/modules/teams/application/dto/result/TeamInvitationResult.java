package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamInvitationResult(
        UUID id,
        UUID invitedUserId,
        UUID invitedBy,
        String role,
        String status,
        String message,
        Instant expiresAt,
        Instant respondedAt,
        Instant createdAt
) {
}
