package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record StreamProjectChatRequest(
        @NotBlank
        @Size(max = 2000)
        @Schema(example = "Que proyectos tienen mayor potencial de incubacion y por que?")
        String question,

        @Schema(description = "Optional project scope. If omitted, retrieval searches all indexed projects within the user AI permission scope.")
        UUID projectId,

        @Schema(example = "LIMA")
        String campusCode
) {
}
