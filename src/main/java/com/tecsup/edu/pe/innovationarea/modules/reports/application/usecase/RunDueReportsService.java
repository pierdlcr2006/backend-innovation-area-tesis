package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.RunDueReportsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportScheduleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class RunDueReportsService implements RunDueReportsUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RunDueReportsService.class);

    private final ReportScheduleRepositoryPort schedules;
    private final GetReportUseCase reports;
    private final GetMentorLoadReportUseCase mentorReports;
    private final EmailSenderPort email;
    private final Clock clock;

    public RunDueReportsService(ReportScheduleRepositoryPort schedules, GetReportUseCase reports,
                                GetMentorLoadReportUseCase mentorReports, EmailSenderPort email, Clock clock) {
        this.schedules = schedules;
        this.reports = reports;
        this.mentorReports = mentorReports;
        this.email = email;
        this.clock = clock;
    }

    @Override
    public void runDue() {
        var now = clock.instant();
        for (ReportSchedule schedule : schedules.findDue(now, 20)) {
            try {
                var next = CronExpression.parse(schedule.cron()).next(
                        ZonedDateTime.ofInstant(now, ZoneId.of(schedule.timeZone())));
                if (next == null || !schedules.claim(schedule.id(), schedule.nextRunAt(), next.toInstant(), now)) {
                    continue;
                }
                var data = schedule.type() == ReportType.MENTOR_LOAD
                        ? mentorReports.get(schedule.createdBy(), schedule.filter()).asReportData()
                        : reports.get(schedule.type(), schedule.filter());
                var body = new StringBuilder("Reporte programado: ").append(data.title()).append("\n")
                        .append("Total de ").append(data.metric()).append(": ").append(data.total()).append("\n");
                data.buckets().forEach(bucket -> body.append(bucket.label()).append(": ")
                        .append(bucket.count()).append("\n"));
                body.append("\nPara descargarlo en ").append(schedule.format().name())
                        .append(", inicia sesión y usa /api/v1/reports/")
                        .append(schedule.type().name()).append("/export?format=").append(schedule.format().name());
                if (schedule.filter().from() != null) {
                    body.append("&from=").append(schedule.filter().from());
                }
                if (schedule.filter().to() != null) {
                    body.append("&to=").append(schedule.filter().to());
                }
                if (schedule.filter().campusCode() != null) {
                    body.append("&campusCode=").append(URLEncoder.encode(schedule.filter().campusCode(), StandardCharsets.UTF_8));
                }
                if (schedule.filter().status() != null) {
                    body.append("&status=").append(URLEncoder.encode(schedule.filter().status(), StandardCharsets.UTF_8));
                }
                email.send(new EmailMessage(schedule.email(), "Reporte programado: " + data.title(),
                        null, body.toString()));
            } catch (RuntimeException exception) {
                LOGGER.warn("No se pudo enviar el reporte programado {}", schedule.id(), exception);
                schedules.recordError(schedule.id(), exception.getMessage());
            }
        }
    }
}
