package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.util.UUID;

public record TeamInvitationUserResult(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
