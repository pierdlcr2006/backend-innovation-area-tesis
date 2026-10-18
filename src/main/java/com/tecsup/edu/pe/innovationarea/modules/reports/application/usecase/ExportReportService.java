package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.dto.ExportedReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ExportReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportExportPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.springframework.stereotype.Service;

@Service
public class ExportReportService implements ExportReportUseCase {

    private final GetReportUseCase reports;
    private final ReportExportPort exporter;

    public ExportReportService(GetReportUseCase reports, ReportExportPort exporter) {
        this.reports = reports;
        this.exporter = exporter;
    }

    @Override
    public ExportedReport export(ReportType type, ReportFilter filter, ReportFormat format) {
        return exporter.export(reports.get(type, filter), format);
    }
}
