package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateCallForApplicationsRequest(
        @Schema(description = "Titulo de la convocatoria. Puede identificar si es regular, ampliada, extraordinaria o segunda oportunidad.", example = "Convocatoria extraordinaria Pitch Competition 2026")
        @NotBlank @Size(max = 180) String title,
        @Schema(description = "Descripcion de la convocatoria.", example = "Convocatoria abierta para postulaciones de proyectos de innovacion.")
        @Size(max = 1200) String description,
        @Schema(description = "Fecha de inicio de recepcion de postulaciones.", example = "2026-06-01")
        @NotNull LocalDate startDate,
        @Schema(description = "Fecha de cierre de recepcion de postulaciones.", example = "2026-06-30")
        @NotNull LocalDate endDate,
        @Schema(
                description = "Estado inicial de la convocatoria. Enum CallStatus: DRAFT, OPEN, CLOSED, ARCHIVED. En creacion solo se permite DRAFT; para abrir o cerrar use PATCH /status. Solo puede existir una convocatoria OPEN por edicion.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status,
        @Schema(description = "Reglas de participacion de la convocatoria.")
        String rules,
        @Schema(description = "Requisitos para participar en la convocatoria.")
        String requirements,
        @Schema(description = "Cantidad maxima de integrantes por equipo.", example = "5")
        @Min(1) Integer maxTeamSize
) {
}
