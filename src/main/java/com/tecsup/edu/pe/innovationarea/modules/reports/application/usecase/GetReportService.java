package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetReportService implements GetReportUseCase {

    private final ReportQueryPort reports;

    public GetReportService(ReportQueryPort reports) {
        this.reports = reports;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportData get(ReportType type, ReportFilter filter) {
        if (type == ReportType.MENTOR_LOAD) {
            throw new BusinessException("REPORT_REQUIRES_OWNER", "El reporte de mentor requiere la ruta autenticada MENTOR_LOAD");
        }
        filter.validateFor(type);
        return reports.query(type, filter);
    }
}
