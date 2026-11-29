package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record ChangeEventEditionStatusCommand(
        UUID eventId,
        UUID editionId,
        String status,
        UUID actorId
) {
}
