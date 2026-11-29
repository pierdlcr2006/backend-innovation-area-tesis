package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.util.UUID;

public record TeamInvitationCandidateResult(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String careerCode,
        String areaCode,
        String photoUrl
) {
}
