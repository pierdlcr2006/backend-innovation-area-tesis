package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record ChangeCallStatusCommand(
        UUID editionId,
        UUID callId,
        String status,
        UUID actorId
) {
}
