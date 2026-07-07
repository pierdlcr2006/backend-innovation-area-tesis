package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCallForApplicationsRequest(
        @Schema(description = "Titulo actualizado de la convocatoria.", example = "Convocatoria extraordinaria Pitch Competition 2026")
        @NotBlank @Size(max = 180) String title,
        @Schema(description = "Descripcion actualizada de la convocatoria.", example = "Nueva oportunidad para postulaciones rezagadas.")
        @Size(max = 1200) String description,
        @Schema(description = "Fecha de inicio actualizada. En estado OPEN no se permite cambiarla.", example = "2026-07-01")
        @NotNull LocalDate startDate,
        @Schema(description = "Fecha de cierre actualizada. En estado OPEN solo se permite extenderla y nunca solaparla con otra convocatoria.", example = "2026-07-20")
        @NotNull LocalDate endDate,
        @Schema(description = "Reglas actualizadas de participacion. No cambia el estado de la convocatoria.")
        String rules,
        @Schema(description = "Requisitos actualizados de participacion. No cambia el estado de la convocatoria.")
        String requirements,
        @Schema(description = "Cantidad maxima de integrantes por equipo. Debe ser mayor a cero; si ya hay postulaciones no se permite reducirlo.", example = "5")
        @Min(1) Integer maxTeamSize
) {
}
