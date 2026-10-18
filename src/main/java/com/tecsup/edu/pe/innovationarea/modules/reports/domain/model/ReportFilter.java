package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.LocalDate;
import java.util.Locale;

public record ReportFilter(LocalDate from, LocalDate to, String campusCode, String status) {

    public ReportFilter {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessException("REPORT_DATE_RANGE_INVALID", "La fecha inicial no puede ser posterior a la final");
        }
        campusCode = normalize(campusCode);
        status = normalize(status);
    }

    public void validateFor(ReportType type) {
        if (campusCode != null && type != ReportType.APPLICATIONS && type != ReportType.PARTICIPATION && type != ReportType.AI_AGENT) {
            throw new BusinessException("REPORT_FILTER_UNSUPPORTED", "El filtro de sede no aplica a este reporte");
        }
        if (status != null && type != ReportType.APPLICATIONS && type != ReportType.PARTICIPATION
                && type != ReportType.CALLS) {
            throw new BusinessException("REPORT_FILTER_UNSUPPORTED", "El filtro de estado no aplica a este reporte");
        }
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
