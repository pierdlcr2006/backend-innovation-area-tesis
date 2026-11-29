package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import java.time.LocalDate;
import java.util.List;

public record MentorReportCharts(List<Week> weeks, List<Hours> hours, List<Progress> progress,
                                List<Delivery> deliveries) {
    public record Week(LocalDate monday, long done, long scheduled) {}
    public record Hours(String project, long minutes) {}
    public record Progress(String project, long done, long pending, long overdue) {}
    public record Delivery(LocalDate due, String project, String milestone) {}
}
