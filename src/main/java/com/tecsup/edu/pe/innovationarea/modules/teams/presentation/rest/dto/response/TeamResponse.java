package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record TeamResponse(
        UUID id,
        String name,
        String description,
        String campusCode,
        String status,
        boolean deleted,
        int version,
        Set<String> tags,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt,
        List<TeamMemberResponse> members,
        List<TeamInvitationResponse> invitations,
        List<TeamProjectResponse> projects,
        List<TeamParticipationResponse> participations
) {
}
