package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una linea de innovacion institucional")
public record CreateInnovationLineRequest(
        @Schema(description = "Codigo estable, solo letras, numeros y guion bajo", example = "TECNOLOGIAS_SOSTENIBLES")
        @NotBlank
        @Size(max = 80)
        @Pattern(regexp = "[A-Za-z0-9_]+")
        String code,

        @Schema(description = "Nombre visible de la linea", example = "Tecnologias sostenibles")
        @NotBlank
        @Size(max = 160)
        String name,

        @Schema(description = "Alcance de la linea", example = "Proyectos para reducir el impacto ambiental")
        @Size(max = 500)
        String description
) {
}
