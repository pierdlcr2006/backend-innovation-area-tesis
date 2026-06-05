package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record StartProjectChatSessionRequest(
        @Size(max = 180)
        @Schema(example = "Revision de proyectos para Pitch Competition")
        String title
) {
}
