package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;

import java.util.UUID;

public interface MentorLoadReportQueryPort {
    MentorLoadReport query(UUID mentorId, ReportFilter filter);
}
