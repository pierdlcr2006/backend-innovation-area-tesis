package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;

import java.util.UUID;

public interface GetMentorLoadReportUseCase {
    ReportData getForExport(UUID mentorId, ReportFilter filter);
    MentorLoadReport get(UUID mentorId, ReportFilter filter);
}
