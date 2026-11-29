package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record UpdateInnovationEventCommand(
        UUID eventId,
        String name,
        String description,
        boolean active,
        UUID actorId
) {
}
