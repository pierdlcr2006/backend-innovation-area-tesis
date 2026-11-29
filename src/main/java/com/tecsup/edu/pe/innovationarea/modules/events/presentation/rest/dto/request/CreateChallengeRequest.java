package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChallengeRequest(
        @Schema(description = "Titulo del reto.", example = "Reto de sostenibilidad institucional")
        @NotBlank @Size(max = 180) String title,
        @Schema(description = "Descripcion corta del reto.", example = "Buscar soluciones tecnologicas para reducir desperdicios.")
        @Size(max = 1200) String description,
        @Schema(description = "Problema que deben resolver los participantes.", example = "Reducir el desperdicio de materiales en laboratorios.")
        @NotBlank String problemStatement,
        @Schema(description = "Resultado esperado de las propuestas.", example = "Prototipo validado o propuesta tecnica viable.")
        String expectedOutcome,
        @Schema(description = "Area, sponsor o aliado que propone el reto.", example = "Centro de Innovacion")
        @Size(max = 180) String sponsor,
        @Schema(description = "Codigo de la linea de innovacion relacionada.", example = "SUSTAINABILITY")
        @Size(max = 80) String innovationLineCode,
        @Schema(
                description = "Estado inicial del reto. En creacion solo se permite DRAFT; para abrir o cerrar usar PATCH /status.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status
) {
}
