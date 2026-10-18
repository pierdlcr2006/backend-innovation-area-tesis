package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;

public interface GetReportUseCase {

    ReportData get(ReportType type, ReportFilter filter);
}
