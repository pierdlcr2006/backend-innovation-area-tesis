package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record DashboardResponse(
        @Schema(description = "Tarjetas y series del tablero; cada entrada tiene un total y los grupos para el gráfico.")
        List<ReportResponse> reports,
        @Schema(description = "Reportes que no pudieron consultarse. Los demás se devuelven normalmente y no se presentan como cero.")
        List<String> unavailableReports
) {
}
