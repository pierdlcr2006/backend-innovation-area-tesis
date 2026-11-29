package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.util.UUID;

public record ApplicationMemberCandidateResponse(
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
