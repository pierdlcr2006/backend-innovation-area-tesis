package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query;

import java.util.UUID;

public record SearchProjectTeamCandidatesQuery(
        UUID projectId,
        String search,
        String campusCode,
        String tag,
        int page,
        int size,
        String sort
) {
}
