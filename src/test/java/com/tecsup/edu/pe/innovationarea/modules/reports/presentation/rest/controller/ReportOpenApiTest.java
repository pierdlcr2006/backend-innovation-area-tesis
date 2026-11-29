package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.dto.ExportedReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ExportReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportExportPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ManageReportSchedulesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportBucket;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetReportUseCase reports;

    @MockitoBean
    private ExportReportUseCase exporter;

    @MockitoBean
    private ManageReportSchedulesUseCase schedules;

    @MockitoBean
    private GetMentorLoadReportUseCase mentorReports;

    @MockitoBean
    private ReportExportPort reportExport;

    @Test
    void documentsReportsChartsExportsAndSchedulingInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs/reports-indicators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/reports/dashboard'].get.summary")
                        .value("Ver tablero de indicadores"))
                .andExpect(jsonPath("$.paths['/v1/reports/{type}'].get.summary")
                        .value("Consultar reporte"))
                .andExpect(jsonPath("$.paths['/v1/reports/{type}/chart'].get.summary")
                        .value("Obtener serie para gráfico"))
                .andExpect(jsonPath("$.paths['/v1/reports/{type}/export'].get.summary")
                        .value("Exportar reporte"))
                .andExpect(jsonPath("$.paths['/v1/reports/schedules'].post.summary")
                        .value("Programar reporte"))
                .andExpect(jsonPath("$.paths['/v1/reports/MENTOR_LOAD'].get.summary")
                        .value("Consultar mi carga y actividad como mentor"));
    }

    @Test
    void protectsReportAndReturnsChartReadyDataAndDownload() throws Exception {
        ReportFilter filter = new ReportFilter(null, null, null, null);
        when(reports.get(eq(ReportType.APPLICATIONS), any())).thenReturn(new ReportData(ReportType.APPLICATIONS,
                List.of(new ReportBucket("SUBMITTED", 3)), filter));
        when(exporter.export(eq(ReportType.APPLICATIONS), any(), eq(ReportFormat.PDF)))
                .thenReturn(new ExportedReport(new byte[]{1, 2}, "reporte-applications.pdf", "application/pdf"));

        mockMvc.perform(get("/v1/reports/APPLICATIONS"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v1/reports/APPLICATIONS/chart").with(authentication(auth(Set.of("REPORT_READ")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.labels[0]").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.values[0]").value(3));
        mockMvc.perform(get("/v1/reports/APPLICATIONS/export").with(authentication(auth(Set.of("REPORT_READ")))))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"reporte-applications.pdf\""));
    }

    @Test
    void dashboardKeepsAvailableReportsWhenOneQueryFails() throws Exception {
        ReportFilter filter = new ReportFilter(null, null, null, null);
        for (ReportType type : ReportType.values()) {
            if (type == ReportType.PARTICIPATION) {
                when(reports.get(eq(type), any())).thenThrow(new DataRetrievalFailureException("consulta no disponible"));
            } else {
                when(reports.get(eq(type), any())).thenReturn(new ReportData(type,
                        List.of(new ReportBucket("grupo", 2)), filter));
            }
        }

        mockMvc.perform(get("/v1/reports/dashboard").with(authentication(auth(Set.of("REPORT_READ")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reports.length()").value(3))
                .andExpect(jsonPath("$.data.unavailableReports[0]").value("PARTICIPATION"));
    }

    @Test
    void schedulesOnlyForAuthorizedUserEmail() throws Exception {
        UUID actorId = UUID.randomUUID();
        var schedule = new ReportSchedule(UUID.randomUUID(), ReportType.APPLICATIONS,
                new ReportFilter(null, null, null, null), ReportFormat.PDF, "0 0 8 * * MON", "America/Lima",
                "coord@tecsup.edu.pe", actorId, true, Instant.parse("2026-10-19T13:00:00Z"), null, null,
                Instant.parse("2026-10-17T10:00:00Z"));
        when(schedules.create(eq(ReportType.APPLICATIONS), any(), eq(ReportFormat.PDF), eq("0 0 8 * * MON"),
                eq("America/Lima"), eq("coord@tecsup.edu.pe"), eq(actorId))).thenReturn(schedule);
        var token = auth(actorId, Set.of("REPORT_SCHEDULE"));
        mockMvc.perform(post("/v1/reports/schedules").with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"type":"APPLICATIONS","format":"PDF","cron":"0 0 8 * * MON","timeZone":"America/Lima"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("coord@tecsup.edu.pe"));
    }

    @Test
    void mentorReportIsOwnOnlyAndExportsThroughItsOwnUseCase() throws Exception {
        UUID teacherId = UUID.randomUUID();
        var teacher = new AuthenticatedUser(teacherId, "mentor@tecsup.edu.pe", "session",
                Set.of("TEACHER"), Set.of("REPORT_READ_OWN"));
        var token = new UsernamePasswordAuthenticationToken(teacher, null, teacher.getAuthorities());
        var summary = new MentorLoadReport(teacherId, null, null, 2, 3, 4, 5);
        when(mentorReports.get(eq(teacherId), any())).thenReturn(summary);
        var report = summary.asReportData();
        when(mentorReports.getForExport(eq(teacherId), any())).thenReturn(report);
        when(reportExport.export(eq(report), eq(ReportFormat.PDF)))
                .thenReturn(new ExportedReport(new byte[]{1, 2}, "reporte-mentor_load.pdf", "application/pdf"));

        mockMvc.perform(get("/v1/reports/MENTOR_LOAD").with(authentication(auth(Set.of("REPORT_READ")))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/v1/reports/MENTOR_LOAD").with(authentication(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mentorId").value(teacherId.toString()))
                .andExpect(jsonPath("$.data.assignedProjects").value(2))
                .andExpect(jsonPath("$.data.evaluations").value(5));
        mockMvc.perform(get("/v1/reports/MENTOR_LOAD/export").with(authentication(token)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"reporte-mentor_load.pdf\""));
    }

    @Test
    void teacherCanScheduleOwnReportButNotInstitutionalReport() throws Exception {
        UUID teacherId = UUID.randomUUID();
        var teacher = new AuthenticatedUser(teacherId, "mentor@tecsup.edu.pe", "session",
                Set.of("TEACHER"), Set.of("REPORT_READ_OWN"));
        var token = new UsernamePasswordAuthenticationToken(teacher, null, teacher.getAuthorities());
        var schedule = new ReportSchedule(UUID.randomUUID(), ReportType.MENTOR_LOAD,
                new ReportFilter(null, null, null, null), ReportFormat.PDF, "0 0 8 * * MON", "America/Lima",
                teacher.email(), teacherId, true, Instant.parse("2026-10-22T13:00:00Z"), null, null,
                Instant.parse("2026-10-21T10:00:00Z"));
        when(schedules.create(eq(ReportType.MENTOR_LOAD), any(), eq(ReportFormat.PDF), any(), any(),
                eq(teacher.email()), eq(teacherId))).thenReturn(schedule);

        mockMvc.perform(post("/v1/reports/schedules").with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"type":"MENTOR_LOAD","format":"PDF","cron":"0 0 8 * * MON","timeZone":"America/Lima"}
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/v1/reports/schedules").with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"type":"APPLICATIONS","format":"PDF","cron":"0 0 8 * * MON","timeZone":"America/Lima"}
                                """))
                .andExpect(status().isForbidden());
    }

    private UsernamePasswordAuthenticationToken auth(Set<String> permissions) {
        return auth(UUID.randomUUID(), permissions);
    }

    private UsernamePasswordAuthenticationToken auth(UUID id, Set<String> permissions) {
        AuthenticatedUser user = new AuthenticatedUser(id, "coord@tecsup.edu.pe", "session", Set.of(), permissions);
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
