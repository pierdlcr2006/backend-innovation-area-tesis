package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command;

import java.util.UUID;

public record ChangeUserStatusCommand(
        UUID userId,
        String status,
        UUID actorId
) {
}
