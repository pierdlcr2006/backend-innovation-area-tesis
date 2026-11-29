package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamInvitationDetailsResult(
        UUID id,
        UUID invitedUserId,
        UUID invitedBy,
        TeamInvitationUserResult invitedUser,
        TeamInvitationUserResult invitedByUser,
        String role,
        String status,
        String message,
        Instant expiresAt,
        Instant respondedAt,
        Instant createdAt
) {
}
