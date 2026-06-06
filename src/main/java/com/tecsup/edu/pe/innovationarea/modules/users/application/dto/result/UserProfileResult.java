package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result;

public record UserProfileResult(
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
