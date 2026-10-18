package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;

import java.util.List;
import java.util.UUID;

public interface ManageReportSchedulesUseCase {

    ReportSchedule create(ReportType type, ReportFilter filter, ReportFormat format, String cron, String timeZone,
                          String email, UUID actorId);

    List<ReportSchedule> list(UUID actorId);

    void deactivate(UUID id, UUID actorId);
}
