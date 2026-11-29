package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEventEditionRequest(
        @Schema(description = "Nombre visible de la edicion.", example = "Pitch Competition 2026 - Mitad de ano")
        @NotBlank @Size(max = 180) String name,
        @Schema(description = "Ano calendario de la edicion.", example = "2026")
        @Min(2020) @Max(2100) int year,
        @Schema(
                description = "Periodo institucional de la edicion.",
                example = "MID_YEAR",
                allowableValues = {"MID_YEAR", "END_YEAR"}
        )
        @NotBlank @Size(max = 30) String period,
        @Schema(description = "Fecha de inicio de la edicion. MID_YEAR debe estar entre enero y junio; END_YEAR entre julio y diciembre.", example = "2026-05-01")
        @NotNull LocalDate startDate,
        @Schema(description = "Fecha de fin de la edicion. Debe pertenecer al mismo ano y periodo declarado.", example = "2026-06-30")
        @NotNull LocalDate endDate,
        @Schema(
                description = "Estado inicial del ciclo de vida. En creacion solo se permite DRAFT; para abrir o cerrar usar PATCH /status.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status
) {
}
