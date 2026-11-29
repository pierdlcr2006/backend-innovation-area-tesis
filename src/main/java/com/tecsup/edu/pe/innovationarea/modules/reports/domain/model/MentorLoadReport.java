package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MentorLoadReport(UUID mentorId, LocalDate from, LocalDate to, long assignedProjects,
                               long sessions, long feedback, long evaluations) {
    public ReportData asReportData() {
        return new ReportData(ReportType.MENTOR_LOAD, List.of(
                new ReportBucket("Proyectos asignados", assignedProjects),
                new ReportBucket("Sesiones", sessions),
                new ReportBucket("Feedback", feedback),
                new ReportBucket("Evaluaciones", evaluations)),
                new ReportFilter(from, to, null, null));
    }
}
