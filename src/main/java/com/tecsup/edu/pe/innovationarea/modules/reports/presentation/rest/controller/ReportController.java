package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ExportReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.GetReportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.ChartResponse;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.DashboardResponse;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.ReportResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/v1/reports")
@Tag(name = "Reportes e indicadores", description = "Indicadores agregados, series para gráficos y exportación de reportes institucionales.")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final GetReportUseCase reports;
    private final ExportReportUseCase exporter;

    public ReportController(GetReportUseCase reports, ExportReportUseCase exporter) {
        this.reports = reports;
        this.exporter = exporter;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Ver tablero de indicadores", description = "Obtiene totales y grupos de postulaciones, participantes, convocatorias y mensajes del agente IA para un rango de fechas. Las fechas son inclusivas en UTC. Si falla la consulta de un reporte, los demás siguen disponibles y unavailableReports indica qué tarjetas no se pudieron calcular; no se sustituyen por ceros.")
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        ReportFilter filter = new ReportFilter(from, to, null, null);
        var cards = new ArrayList<ReportResponse>();
        var unavailable = new ArrayList<String>();
        for (ReportType type : ReportType.values()) {
            if (type == ReportType.MENTOR_LOAD) {
                continue;
            }
            try {
                cards.add(ReportResponse.from(reports.get(type, filter)));
            } catch (DataAccessException exception) {
                log.error("No se pudo calcular el reporte {} del tablero", type, exception);
                unavailable.add(type.name());
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(new DashboardResponse(cards, unavailable)));
    }

    @GetMapping("/{type}")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Consultar reporte", description = "Tipos: APPLICATIONS (por estado), PARTICIPATION (participantes únicos por sede), CALLS (por estado) y AI_AGENT (mensajes por rol). Permite filtrar fechas inclusivas, sede y estado cuando correspondan.")
    public ResponseEntity<ApiResponse<ReportResponse>> get(@PathVariable String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(ReportResponse.from(reports.get(ReportType.parse(type),
                new ReportFilter(from, to, campusCode, status)))));
    }

    @GetMapping("/{type}/chart")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Obtener serie para gráfico", description = "Devuelve etiquetas y valores alineados para representar el reporte filtrado como barras, línea o pastel en el frontend.")
    public ResponseEntity<ApiResponse<ChartResponse>> chart(@PathVariable String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(ChartResponse.from(reports.get(ReportType.parse(type),
                new ReportFilter(from, to, campusCode, status)))));
    }

    @GetMapping("/{type}/export")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Exportar reporte", description = "Genera una descarga PDF o XLSX a partir del mismo conjunto de datos y filtros que la vista y el gráfico. Use format=PDF o format=XLSX.")
    public ResponseEntity<byte[]> export(@PathVariable String type,
            @RequestParam(defaultValue = "PDF") String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String status) {
        var result = exporter.export(ReportType.parse(type), new ReportFilter(from, to, campusCode, status),
                ReportFormat.parse(format));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(result.mediaType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.fileName() + "\"")
                .body(result.content());
    }
}
