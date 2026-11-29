package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record StreamApplicationChatRequest(
        @NotBlank
        @Size(max = 2000)
        @Schema(example = "Evalua la postulacion subida y menciona fortalezas, riesgos y oportunidades.")
        String question,

        @Schema(description = "Optional application scope. If omitted, retrieval searches all indexed applications within the user AI permission scope.")
        UUID applicationId,

        @Schema(example = "LIMA")
        String campusCode
) {
}
