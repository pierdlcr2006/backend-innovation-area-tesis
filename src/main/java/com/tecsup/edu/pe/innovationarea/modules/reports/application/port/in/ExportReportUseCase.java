package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.dto.ExportedReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;

public interface ExportReportUseCase {

    ExportedReport export(ReportType type, ReportFilter filter, ReportFormat format);
}
