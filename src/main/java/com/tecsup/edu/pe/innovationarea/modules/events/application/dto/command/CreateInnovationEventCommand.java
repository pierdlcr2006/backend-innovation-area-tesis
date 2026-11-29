package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record CreateInnovationEventCommand(
        String type,
        String name,
        String description,
        UUID actorId
) {
}
