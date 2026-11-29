package com.tecsup.edu.pe.innovationarea.modules.reports.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportScheduleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportBucket;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportScheduleServicesTest {

    private final Instant now = Instant.parse("2026-10-17T10:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
    private final ReportScheduleRepositoryPort repository = mock(ReportScheduleRepositoryPort.class);

    @Test
    void createsNextExecutionAndRejectsInvalidCron() {
        var service = new ManageReportSchedulesService(repository, clock);
        ReportFilter filter = new ReportFilter(null, null, "LIMA", null);

        var schedule = service.create(ReportType.APPLICATIONS, filter, ReportFormat.PDF,
                "0 0 8 * * MON", "America/Lima", "coord@tecsup.edu.pe", UUID.randomUUID());

        assertThat(schedule.nextRunAt()).isAfter(now);
        assertThat(schedule.email()).isEqualTo("coord@tecsup.edu.pe");
        verify(repository).create(schedule);
        assertThatThrownBy(() -> service.create(ReportType.APPLICATIONS, filter, ReportFormat.PDF,
                "wrong", "America/Lima", "coord@tecsup.edu.pe", UUID.randomUUID()))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.create(ReportType.APPLICATIONS, filter, ReportFormat.PDF,
                "* * * * * *", "America/Lima", "coord@tecsup.edu.pe", UUID.randomUUID()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void claimsDueReportAndEmailsSummary() {
        ReportFilter filter = new ReportFilter(null, null, null, "SUBMITTED");
        ReportSchedule schedule = new ReportSchedule(UUID.randomUUID(), ReportType.APPLICATIONS, filter,
                ReportFormat.XLSX, "0 0 8 * * MON", "America/Lima", "coord@tecsup.edu.pe", UUID.randomUUID(),
                true, now.minusSeconds(60), null, null, now.minusSeconds(3600));
        when(repository.findDue(now, 20)).thenReturn(List.of(schedule));
        when(repository.claim(any(), any(), any(), any())).thenReturn(true);
        GetReportUseCase reports = mock(GetReportUseCase.class);
        when(reports.get(ReportType.APPLICATIONS, filter)).thenReturn(new ReportData(ReportType.APPLICATIONS,
                List.of(new ReportBucket("SUBMITTED", 4)), filter));
        EmailSenderPort email = mock(EmailSenderPort.class);

        new RunDueReportsService(repository, reports, mock(com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase.class), email, clock).runDue();

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(email).send(sent.capture());
        assertThat(sent.getValue().to()).isEqualTo("coord@tecsup.edu.pe");
        assertThat(sent.getValue().textBody()).contains("Total de postulaciones: 4", "status=SUBMITTED");
    }

    @Test
    void scheduledMentorReportUsesItsCreatorAsQueryScope() {
        UUID teacherId = UUID.randomUUID();
        ReportFilter filter = new ReportFilter(null, null, null, null);
        ReportSchedule schedule = new ReportSchedule(UUID.randomUUID(), ReportType.MENTOR_LOAD, filter,
                ReportFormat.PDF, "0 0 8 * * MON", "America/Lima", "mentor@tecsup.edu.pe", teacherId,
                true, now.minusSeconds(60), null, null, now.minusSeconds(3600));
        when(repository.findDue(now, 20)).thenReturn(List.of(schedule));
        when(repository.claim(any(), any(), any(), any())).thenReturn(true);
        GetMentorLoadReportUseCase mentorReports = mock(GetMentorLoadReportUseCase.class);
        when(mentorReports.get(teacherId, filter)).thenReturn(new MentorLoadReport(teacherId, null, null, 2, 3, 4, 5));
        EmailSenderPort email = mock(EmailSenderPort.class);

        new RunDueReportsService(repository, mock(GetReportUseCase.class), mentorReports, email, clock).runDue();

        verify(mentorReports).get(teacherId, filter);
        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(email).send(sent.capture());
        assertThat(sent.getValue().textBody()).contains("MENTOR_LOAD/export", "Total de actividades: 14");
    }
}
