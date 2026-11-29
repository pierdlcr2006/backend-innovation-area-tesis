package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddProjectCommentRequest(
        @Schema(description = "Texto del comentario o feedback, de hasta 2000 caracteres.", example = "Revisar la validación del prototipo antes del siguiente hito")
        @NotBlank @Size(max = 2000) String content
) {
}
