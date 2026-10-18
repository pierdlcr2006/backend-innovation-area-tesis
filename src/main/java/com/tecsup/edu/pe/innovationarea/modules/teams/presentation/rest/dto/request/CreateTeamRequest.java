package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(description = "Datos para crear un equipo independiente")
public record CreateTeamRequest(
        @Schema(description = "Nombre visible del equipo", example = "EcoInnovadores")
        @NotBlank
        @Size(max = 180)
        String name,

        @Schema(description = "Objetivo o descripcion del equipo")
        @Size(max = 1200)
        String description,

        @Schema(description = "Codigo de sede institucional", example = "LIMA")
        @NotBlank
        @Size(max = 40)
        String campusCode,

        @Schema(description = "Etiquetas para busqueda y clasificacion", example = "[\"sostenibilidad\", \"software\"]")
        Set<@Size(max = 50) String> tags
) {
}
