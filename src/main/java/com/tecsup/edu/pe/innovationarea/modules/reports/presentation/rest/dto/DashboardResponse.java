package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record DashboardResponse(
        @Schema(description = "Tarjetas y series del tablero; cada entrada tiene un total y los grupos para el gráfico.")
        List<ReportResponse> reports
) {
}
