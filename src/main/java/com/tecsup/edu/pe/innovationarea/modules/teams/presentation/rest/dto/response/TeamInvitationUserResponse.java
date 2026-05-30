package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.util.UUID;

public record TeamInvitationUserResponse(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
