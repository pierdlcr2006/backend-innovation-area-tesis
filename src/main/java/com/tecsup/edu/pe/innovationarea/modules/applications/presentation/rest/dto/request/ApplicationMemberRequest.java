package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ApplicationMemberRequest(
        @NotNull
        @Schema(description = "Identificador de un usuario activo que integra el equipo. Sus datos personales se obtienen del modulo de usuarios.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID userId
) {
}
