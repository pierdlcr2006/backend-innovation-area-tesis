package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record ReportScheduleResponse(
        UUID id,
        String type,
        String format,
        String cron,
        String timeZone,
        String email,
        @Schema(description = "Filtros guardados para cada ejecución.") ReportFilter filters,
        boolean active,
        @Schema(description = "Próxima ejecución programada en UTC.") Instant nextRunAt,
        @Schema(description = "Última ejecución intentada en UTC.") Instant lastRunAt,
        @Schema(description = "Último error de generación o envío, si existe.") String lastError
) {
    public static ReportScheduleResponse from(ReportSchedule schedule) {
        return new ReportScheduleResponse(schedule.id(), schedule.type().name(), schedule.format().name(),
                schedule.cron(), schedule.timeZone(), schedule.email(), schedule.filter(), schedule.active(), schedule.nextRunAt(),
                schedule.lastRunAt(), schedule.lastError());
    }
}
