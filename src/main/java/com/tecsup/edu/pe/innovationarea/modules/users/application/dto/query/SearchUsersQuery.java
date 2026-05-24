package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query;

public record SearchUsersQuery(
        String search,
        String userType,
        String status,
        String campusCode,
        String careerCode,
        String areaCode,
        String roleCode,
        int page,
        int size,
        String sort
) {
}
