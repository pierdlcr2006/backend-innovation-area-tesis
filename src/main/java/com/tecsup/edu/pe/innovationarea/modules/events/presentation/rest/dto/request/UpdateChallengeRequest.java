package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateChallengeRequest(
        @Schema(description = "Titulo actualizado del reto. En estado OPEN con postulaciones no se permite cambiarlo.", example = "Reto de sostenibilidad institucional")
        @NotBlank @Size(max = 180) String title,
        @Schema(description = "Descripcion actualizada del reto. Puede usarse para aclaraciones operativas.", example = "Buscar soluciones tecnologicas para reducir desperdicios.")
        @Size(max = 1200) String description,
        @Schema(description = "Problema actualizado que deben resolver los participantes. En estado OPEN con postulaciones no se permite cambiarlo.", example = "Reducir el desperdicio de materiales en laboratorios.")
        @NotBlank String problemStatement,
        @Schema(description = "Resultado esperado actualizado de las propuestas.", example = "Prototipo validado o propuesta tecnica viable.")
        String expectedOutcome,
        @Schema(description = "Area, sponsor o aliado actualizado que propone el reto.", example = "Centro de Innovacion")
        @Size(max = 180) String sponsor,
        @Schema(description = "Codigo actualizado de la linea de innovacion. En estado OPEN con postulaciones no se permite cambiarlo.", example = "SUSTAINABILITY")
        @Size(max = 80) String innovationLineCode
) {
}
