package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TeamInvitationResponse(
        UUID id,
        UUID invitedUserId,
        UUID invitedBy,
        TeamInvitationUserResponse invitedUser,
        TeamInvitationUserResponse invitedByUser,
        String role,
        String status,
        String message,
        Instant expiresAt,
        Instant respondedAt,
        Instant createdAt
) {
}
