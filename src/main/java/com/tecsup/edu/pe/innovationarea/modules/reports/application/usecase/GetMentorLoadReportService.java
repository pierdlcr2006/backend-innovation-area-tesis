package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.MentorLoadReportQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetMentorLoadReportService implements GetMentorLoadReportUseCase {
    private final MentorLoadReportQueryPort query;

    public GetMentorLoadReportService(MentorLoadReportQueryPort query) {
        this.query = query;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportData getForExport(UUID mentorId, ReportFilter filter) {
        return get(mentorId, filter).asReportData().withMentorCharts(query.charts(mentorId, filter));
    }

    @Override
    @Transactional(readOnly = true)
    public MentorLoadReport get(UUID mentorId, ReportFilter filter) {
        filter.validateFor(com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType.MENTOR_LOAD);
        return query.query(mentorId, filter);
    }
}
