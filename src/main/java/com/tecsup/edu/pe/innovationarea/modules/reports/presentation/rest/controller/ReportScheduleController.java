package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.ManageReportSchedulesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.CreateReportScheduleRequest;
import com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto.ReportScheduleResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/reports/schedules")
@Tag(name = "Programación de reportes", description = "Cron persistente de reportes enviados al correo del usuario autenticado.")
public class ReportScheduleController {

    private final ManageReportSchedulesUseCase schedules;

    public ReportScheduleController(ManageReportSchedulesUseCase schedules) {
        this.schedules = schedules;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('REPORT_SCHEDULE')")
    @Operation(summary = "Programar reporte", description = "Crea una programación persistente con intervalo mínimo de una hora. Envía un resumen al correo del usuario autenticado en cada ejecución; el archivo se descarga con autenticación desde el endpoint de exportación.")
    public ResponseEntity<ApiResponse<ReportScheduleResponse>> create(
            @Valid @RequestBody CreateReportScheduleRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var schedule = schedules.create(ReportType.parse(request.type()),
                new ReportFilter(request.from(), request.to(), request.campusCode(), request.status()),
                ReportFormat.parse(request.format()), request.cron(), request.timeZone(), actor.email(), actor.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ReportScheduleResponse.from(schedule)));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('REPORT_SCHEDULE')")
    @Operation(summary = "Listar mis reportes programados", description = "Muestra únicamente las programaciones creadas por el usuario autenticado, incluso las desactivadas.")
    public ResponseEntity<ApiResponse<List<ReportScheduleResponse>>> list(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(schedules.list(actor.id()).stream()
                .map(ReportScheduleResponse::from).toList()));
    }

    @DeleteMapping("/{scheduleId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('REPORT_SCHEDULE')")
    @Operation(summary = "Desactivar reporte programado", description = "Detiene las siguientes ejecuciones de una programación propia; conserva el historial de ejecución.")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID scheduleId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        schedules.deactivate(scheduleId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
