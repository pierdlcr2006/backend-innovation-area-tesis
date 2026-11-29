package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query;

import java.util.UUID;

public record SearchApplicationMemberCandidatesQuery(
        UUID editionId,
        UUID actorId,
        String search,
        String campusCode,
        String careerCode,
        int page,
        int size,
        String sort
) {
}
