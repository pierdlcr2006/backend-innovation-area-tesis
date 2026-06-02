package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.util.UUID;

public record EventEditionEventResponse(
        UUID id,
        String type,
        String name,
        boolean active
) {
}
