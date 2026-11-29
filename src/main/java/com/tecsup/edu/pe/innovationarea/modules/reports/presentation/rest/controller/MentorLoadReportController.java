package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetMentorLoadReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportExportPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.MentorLoadResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/reports/MENTOR_LOAD")
@Tag(name = "Reportes e indicadores", description = "Indicadores y descargas, con alcance propio para docentes.")
public class MentorLoadReportController {
    private final GetMentorLoadReportUseCase reports;
    private final ReportExportPort exporter;

    public MentorLoadReportController(GetMentorLoadReportUseCase reports, ReportExportPort exporter) {
        this.reports = reports;
        this.exporter = exporter;
    }

    @GetMapping
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('REPORT_READ_OWN')")
    @Operation(summary = "Consultar mi carga y actividad como mentor", description = "Resume solo la actividad del docente autenticado: proyectos asignados, sesiones no canceladas, feedback y evaluaciones. from y to son fechas inclusivas en UTC; sin fechas se consulta todo el historial. No acepta identificadores de otros docentes.")
    public ResponseEntity<ApiResponse<MentorLoadResponse>> get(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(MentorLoadResponse.from(
                reports.get(actor.id(), new ReportFilter(from, to, null, null)))));
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('REPORT_READ_OWN')")
    @Operation(summary = "Exportar mi informe de mentor", description = "Descarga PDF o XLSX con los totales, las cuatro gráficas y, en Excel, sus datos tabulares. Sesiones y horas usan el período inclusivo. Hitos y próximas entregas reflejan el estado actual. El backend toma la identidad del token; no admite mentorId ajeno.")
    public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "PDF") String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = exporter.export(reports.getForExport(actor.id(), new ReportFilter(from, to, null, null)),
                ReportFormat.parse(format));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(result.mediaType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.fileName() + "\"")
                .body(result.content());
    }
}
