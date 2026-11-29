package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result;

import java.util.UUID;

public record PublicUserProfileResult(
        UUID id,
        String firstName,
        String lastName,
        String fullName,
        String photoUrl,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType
) {
}
