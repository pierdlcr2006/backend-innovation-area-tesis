package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query;

import java.util.UUID;

public record SearchTeamsQuery(
        String search,
        String campusCode,
        String status,
        UUID memberId,
        UUID projectId,
        String tag,
        int page,
        int size,
        String sort
) {
}
