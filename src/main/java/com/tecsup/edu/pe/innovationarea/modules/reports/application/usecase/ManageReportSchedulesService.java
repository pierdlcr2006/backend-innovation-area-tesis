package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ManageReportSchedulesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportScheduleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ManageReportSchedulesService implements ManageReportSchedulesUseCase {

    private final ReportScheduleRepositoryPort schedules;
    private final Clock clock;

    public ManageReportSchedulesService(ReportScheduleRepositoryPort schedules, Clock clock) {
        this.schedules = schedules;
        this.clock = clock;
    }

    @Override
    public ReportSchedule create(ReportType type, ReportFilter filter, ReportFormat format, String cron,
                                 String timeZone, String email, UUID actorId) {
        filter.validateFor(type);
        ZoneId zone;
        CronExpression expression;
        try {
            zone = ZoneId.of(timeZone);
            expression = CronExpression.parse(cron);
        } catch (RuntimeException exception) {
            throw new BusinessException("REPORT_SCHEDULE_INVALID", "Zona horaria o expresión cron inválida; use seis campos: segundo minuto hora día mes semana");
        }
        ZonedDateTime next = expression.next(ZonedDateTime.now(clock).withZoneSameInstant(zone));
        if (next == null) {
            throw new BusinessException("REPORT_SCHEDULE_INVALID", "La expresión cron no produce una ejecución futura");
        }
        ZonedDateTime following = expression.next(next);
        if (following != null && Duration.between(next, following).compareTo(Duration.ofHours(1)) < 0) {
            throw new BusinessException("REPORT_SCHEDULE_TOO_FREQUENT", "El intervalo del reporte programado debe ser de al menos una hora");
        }
        var schedule = new ReportSchedule(UUID.randomUUID(), type, filter, format, cron, zone.getId(), email,
                actorId, true, next.toInstant(), null, null, clock.instant());
        schedules.create(schedule);
        return schedule;
    }

    @Override
    public List<ReportSchedule> list(UUID actorId) {
        return schedules.listByCreator(actorId);
    }

    @Override
    public void deactivate(UUID id, UUID actorId) {
        if (!schedules.deactivate(id, actorId)) {
            throw new BusinessException("REPORT_SCHEDULE_NOT_FOUND", "No existe una programación activa propia con ese identificador");
        }
    }
}
