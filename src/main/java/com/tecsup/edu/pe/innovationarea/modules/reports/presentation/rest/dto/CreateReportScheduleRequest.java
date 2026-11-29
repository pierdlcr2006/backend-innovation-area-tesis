package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateReportScheduleRequest(
        @Schema(description = "APPLICATIONS, PARTICIPATION, CALLS o AI_AGENT para reportes institucionales; MENTOR_LOAD solo para docentes y con alcance propio.", example = "MENTOR_LOAD")
        @NotBlank String type,
        @Schema(description = "PDF o XLSX.", example = "PDF")
        @NotBlank String format,
        @Schema(description = "Cron de seis campos: segundo minuto hora día mes día-semana. Ejemplo: cada lunes a las 08:00.", example = "0 0 8 * * MON")
        @NotBlank @Size(max = 120) String cron,
        @Schema(description = "Zona horaria IANA.", example = "America/Lima")
        @NotBlank String timeZone,
        @Schema(description = "Fecha inicial inclusiva en UTC.") LocalDate from,
        @Schema(description = "Fecha final inclusiva en UTC.") LocalDate to,
        @Schema(description = "Filtro de sede si aplica.") String campusCode,
        @Schema(description = "Filtro de estado si aplica.") String status
) {
}
