package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;

public interface ReportQueryPort {

    ReportData query(ReportType type, ReportFilter filter);
}
