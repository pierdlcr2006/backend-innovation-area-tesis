package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

public record UserProfileResponse(
        String id,
        String firstName,
        String lastName,
        String fullName,
        String institutionalEmail,
        String personalEmail,
        String dni,
        String phone,
        String photoUrl,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType,
        String status
) {
}
