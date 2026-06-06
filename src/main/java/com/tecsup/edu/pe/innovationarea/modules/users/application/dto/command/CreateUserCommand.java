package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command;

import java.util.UUID;

public record CreateUserCommand(
        String firstName,
        String lastName,
        String institutionalEmail,
        String personalEmail,
        String dni,
        String phone,
        String photoUrl,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType,
        String status,
        String provider,
        UUID actorId
) {
}
