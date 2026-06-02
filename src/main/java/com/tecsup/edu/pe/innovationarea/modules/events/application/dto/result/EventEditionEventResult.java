package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.util.UUID;

public record EventEditionEventResult(
        UUID id,
        String type,
        String name,
        boolean active
) {
}
