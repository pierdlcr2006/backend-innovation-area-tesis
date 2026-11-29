package com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReportScheduleRepositoryPort {

    void create(ReportSchedule schedule);

    List<ReportSchedule> listByCreator(UUID creatorId);

    boolean deactivate(UUID id, UUID creatorId);

    List<ReportSchedule> findDue(Instant now, int limit);

    boolean claim(UUID id, Instant dueAt, Instant nextRunAt, Instant now);

    void recordError(UUID id, String error);
}
