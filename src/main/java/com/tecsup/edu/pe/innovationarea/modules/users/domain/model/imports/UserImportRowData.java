package com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports;

public record UserImportRowData(
        String firstName,
        String lastName,
        String institutionalEmail,
        String personalEmail,
        String dni,
        String phone,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType,
        String requestedStatus
) {
}
