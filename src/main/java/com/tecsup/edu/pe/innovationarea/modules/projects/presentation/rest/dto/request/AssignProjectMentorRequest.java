package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignProjectMentorRequest(
        @Schema(description = "Identificador de un usuario activo que acompañará el proyecto.")
        @NotNull UUID mentorId
) {
}
