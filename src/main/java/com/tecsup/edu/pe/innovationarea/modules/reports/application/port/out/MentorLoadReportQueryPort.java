package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorReportCharts;

import java.util.UUID;

public interface MentorLoadReportQueryPort {
    MentorReportCharts charts(UUID mentorId, ReportFilter filter);
    MentorLoadReport query(UUID mentorId, ReportFilter filter);
}
