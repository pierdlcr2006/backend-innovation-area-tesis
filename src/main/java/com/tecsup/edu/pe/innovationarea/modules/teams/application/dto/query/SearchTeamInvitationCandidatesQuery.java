package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query;

import java.util.UUID;

public record SearchTeamInvitationCandidatesQuery(
        UUID teamId,
        UUID actorId,
        String search,
        String userType,
        String campusCode,
        String careerCode,
        String areaCode,
        int page,
        int size,
        String sort
) {
}
