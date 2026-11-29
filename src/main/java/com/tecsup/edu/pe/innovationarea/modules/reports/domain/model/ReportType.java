package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;

public enum ReportType {
    APPLICATIONS("Postulaciones", "postulaciones"),
    PARTICIPATION("Participación", "participantes"),
    CALLS("Convocatorias", "convocatorias"),
    AI_AGENT("Agente IA", "mensajes"),
    MENTOR_LOAD("Carga y actividad del mentor", "actividades");

    private final String title;
    private final String metric;

    ReportType(String title, String metric) {
        this.title = title;
        this.metric = metric;
    }

    public String title() {
        return title;
    }

    public String metric() {
        return metric;
    }

    public static ReportType parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new BusinessException("REPORT_TYPE_INVALID", "Tipo de reporte inválido: use APPLICATIONS, PARTICIPATION, CALLS, AI_AGENT o MENTOR_LOAD");
        }
    }
}
