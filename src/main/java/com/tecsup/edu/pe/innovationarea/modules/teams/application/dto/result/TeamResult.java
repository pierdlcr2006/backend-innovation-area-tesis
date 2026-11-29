package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record TeamResult(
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
        List<TeamMemberResult> members,
        List<TeamInvitationResult> invitations,
        List<TeamProjectResult> projects,
        List<TeamParticipationResult> participations
) {
}
