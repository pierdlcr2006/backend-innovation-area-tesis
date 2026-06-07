package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.util.UUID;

public record ApplicationMemberCandidateResult(
        UUID id,
        String fullName,
        String institutionalEmail,
        String dni,
        String phone,
        String userType,
        String campusCode,
        String careerCode,
        String areaCode,
        String photoUrl
) {
}
