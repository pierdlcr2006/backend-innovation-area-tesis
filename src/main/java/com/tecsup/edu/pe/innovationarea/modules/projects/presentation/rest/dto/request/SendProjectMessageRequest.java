package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendProjectMessageRequest(
        @Schema(description = "Texto del mensaje para mentor y equipo, entre 1 y 4000 caracteres.", example = "Revisé el avance; ¿podemos validar el prototipo el viernes?")
        @NotBlank @Size(max = 4000) String text
) {}
