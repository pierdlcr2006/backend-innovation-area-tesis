package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record ChartResponse(
        @Schema(description = "Tipo del reporte.") String type,
        @Schema(description = "Etiquetas en el orden de los valores.") List<String> labels,
        @Schema(description = "Valores numéricos para barras, líneas o pastel.") List<Long> values,
        @Schema(description = "Unidad de los valores.") String metric,
        @Schema(description = "Filtros efectivos aplicados a la consulta.") ReportFilter filters
) {
    public static ChartResponse from(ReportData data) {
        return new ChartResponse(data.type().name(), data.buckets().stream().map(bucket -> bucket.label()).toList(),
                data.buckets().stream().map(bucket -> bucket.count()).toList(), data.metric(), data.filters());
    }
}
