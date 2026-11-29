package com.tecsup.edu.pe.innovationarea.modules.users.domain.model;

import java.util.UUID;

public record UserProfile(
        UUID id,
        String fullName,
        String institutionalEmail,
        String personalEmail,
        String phone,
        String photoUrl,
        String campusCode,
        String careerCode,
        String areaCode,
        UserType userType,
        UserStatus status
) {
}
