package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.dto.ExportedReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;

public interface ReportExportPort {

    ExportedReport export(ReportData data, ReportFormat format);
}
