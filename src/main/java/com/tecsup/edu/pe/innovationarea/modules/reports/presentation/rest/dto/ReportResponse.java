package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportBucket;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record ReportResponse(
        @Schema(description = "Tipo del reporte.") String type,
        @Schema(description = "Título para mostrar.") String title,
        @Schema(description = "Unidad de la métrica.") String metric,
        @Schema(description = "Suma de los grupos incluidos.") long total,
        @Schema(description = "Grupos de datos listos para tabla o gráfico.") List<ReportBucket> buckets,
        @Schema(description = "Filtros efectivos aplicados a la consulta.") ReportFilter filters
) {
    public static ReportResponse from(ReportData data) {
        return new ReportResponse(data.type().name(), data.title(), data.metric(), data.total(), data.buckets(), data.filters());
    }
}
