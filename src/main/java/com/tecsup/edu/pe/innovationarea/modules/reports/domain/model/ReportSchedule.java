package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ReportSchedule(
        UUID id,
        ReportType type,
        ReportFilter filter,
        ReportFormat format,
        String cron,
        String timeZone,
        String email,
        UUID createdBy,
        boolean active,
        Instant nextRunAt,
        Instant lastRunAt,
        String lastError,
        Instant createdAt
) {
}
