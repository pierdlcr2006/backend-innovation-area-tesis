package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command;

import java.util.UUID;

public record UpdateMyProfileCommand(
        UUID userId,
        String firstName,
        String lastName,
        String personalEmail,
        String phone,
        String photoUrl
) {
}
