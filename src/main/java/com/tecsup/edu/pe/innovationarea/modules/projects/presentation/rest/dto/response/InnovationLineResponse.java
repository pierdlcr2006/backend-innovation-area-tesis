package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.util.UUID;

public record InnovationLineResponse(
        UUID id,
        String code,
        String name,
        String description,
        boolean active
) {
}
