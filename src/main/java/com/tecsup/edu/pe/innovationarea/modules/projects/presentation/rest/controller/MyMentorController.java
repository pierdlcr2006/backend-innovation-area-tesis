package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorDashboardUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMentorAlertsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RespondMentorAssignmentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorAssignmentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorAlertResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorDashboardResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorDashboardWorkResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorProjectOverviewResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/mentors/me")
@Tag(name = "Mi mentoría", description = "Consultas del docente sobre los proyectos donde figura como mentor activo.")
@SecurityRequirement(name = "bearerAuth")
public class MyMentorController {
    private final GetMyMentorProjectsUseCase projects;
    private final GetMyMentorDashboardUseCase dashboard;
    private final RespondMentorAssignmentUseCase assignments;
    private final GetMentorAlertsUseCase alerts;

    public MyMentorController(GetMyMentorProjectsUseCase projects, GetMyMentorDashboardUseCase dashboard,
                              RespondMentorAssignmentUseCase assignments, GetMentorAlertsUseCase alerts) {
        this.projects = projects;
        this.dashboard = dashboard;
        this.assignments = assignments;
        this.alerts = alerts;
    }

    @GetMapping("/assignments")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Ver mis invitaciones de mentoría", description = "Lista únicamente las asignaciones del docente autenticado, con estado PENDING, ACCEPTED, REJECTED o SUPERSEDED y fechas de asignación y respuesta.")
    public ResponseEntity<ApiResponse<List<MentorAssignmentResponse>>> assignments(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(assignments.listMine(actor.id()).stream()
                .map(MentorAssignmentResponse::from).toList()));
    }

    @GetMapping("/assignments/page")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Paginar mis invitaciones de mentoría",
            description = "Filtra las asignaciones del docente autenticado por nombre del proyecto, estado o identificador de invitación. Página desde cero, tamaño de 1 a 50 y pendientes primero.")
    public ResponseEntity<ApiResponse<PageResponse<MentorAssignmentResponse>>> assignmentPage(
            @AuthenticationPrincipal AuthenticatedUser actor, @RequestParam(required = false) String q,
            @RequestParam(required = false) MentorAssignment.Status status,
            @RequestParam(required = false) UUID assignmentId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = assignments.pageMine(actor.id(), q, status, assignmentId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.content().stream().map(MentorAssignmentResponse::from).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages(), result.first(), result.last())));
    }

    public record AssignmentProjectResponse(String summary) { }

    @GetMapping("/assignments/{assignmentId}/project")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Consultar el resumen de un proyecto invitado",
            description = "Exige que la asignación pertenezca al docente autenticado, con cualquier estado. Devuelve 404 si no está disponible.")
    public ResponseEntity<ApiResponse<AssignmentProjectResponse>> assignmentProject(
            @AuthenticationPrincipal AuthenticatedUser actor, @PathVariable UUID assignmentId) {
        var detail = assignments.projectDetail(actor.id(), assignmentId);
        return ResponseEntity.ok(ApiResponse.ok(new AssignmentProjectResponse(detail.summary())));
    }

    @GetMapping(value = "/assignments/{assignmentId}/project/cover", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Consultar la portada de un proyecto invitado",
            description = "Usa el mismo alcance del resumen. Solo devuelve la imagen del proyecto, o 404 si no hay portada.")
    public ResponseEntity<byte[]> assignmentProjectCover(
            @AuthenticationPrincipal AuthenticatedUser actor, @PathVariable UUID assignmentId) {
        var detail = assignments.projectDetail(actor.id(), assignmentId);
        return coverResponse(dashboard.projectCover(detail.projectId()));
    }

    @GetMapping("/projects")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ')")
    @Operation(summary = "Ver mis proyectos como mentor", description = "Devuelve solo proyectos con asignación de mentor activa. Incluye estado, avance porcentual, hitos vencidos y próximos, último feedback y equipo vinculado.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Proyectos asignados recuperados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Se requiere rol docente y permiso de lectura")
    })
    public ResponseEntity<ApiResponse<List<MentorProjectOverviewResponse>>> projects(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(projects.get(actor.id()).stream().map(MyMentorController::projectResponse).toList()));
    }

    @GetMapping("/projects/page")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ')")
    @Operation(summary = "Paginar mis proyectos asesorados", description = "Filtra por proyecto o equipo (q, hasta 120 caracteres) y estado del proyecto (status). Página desde cero y tamaño de 1 a 50.")
    public ResponseEntity<ApiResponse<PageResponse<MentorProjectOverviewResponse>>> projectPage(
            @AuthenticationPrincipal AuthenticatedUser actor, @RequestParam(required = false) String q,
            @RequestParam(required = false) ProjectStatus status, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {
        var result = projects.page(actor.id(), q, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.content().stream().map(MyMentorController::projectResponse).toList(), result.page(),
                result.size(), result.totalElements(), result.totalPages(), result.first(), result.last())));
    }

    private static MentorProjectOverviewResponse projectResponse(MentorProjectOverviewResult project) {
        return new MentorProjectOverviewResponse(
                project.projectId(), project.projectName(), project.status(), project.completedPercentage(),
                project.totalStages(), project.completedStages(), project.overdueStages(), project.upcomingStages(),
                project.nextDueDate(), project.lastFeedback(), project.lastFeedbackAt(), project.teamId(),
                project.teamName(), project.updatedAt());
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ')")
    @Operation(summary = "Ver mi dashboard de mentoría", description = "Devuelve la próxima asesoría, los pendientes accionables y hasta cinco hitos propios por vencer, además de las métricas de mentoría.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard recuperado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Se requiere rol docente y permiso de lectura")
    })
    public ResponseEntity<ApiResponse<MentorDashboardResponse>> dashboard(@AuthenticationPrincipal AuthenticatedUser actor) {
        var result = dashboard.get(actor.id());
        var upcoming = result.upcomingDeliveries().stream().map(item -> new MentorDashboardResponse.UpcomingDeliveryResponse(
                item.projectId(), item.projectName(), item.nextDueDate(), item.upcomingStages())).toList();
        var alerts = result.alerts().stream().map(item -> new MentorDashboardResponse.OverdueAlertResponse(
                item.projectId(), item.projectName(), item.overdueStages())).toList();
        return ResponseEntity.ok(ApiResponse.ok(new MentorDashboardResponse(result.activeProjects(), upcoming, alerts,
                result.upcomingSessions(), result.pendingEvaluations(), result.unavailableMetrics(),
                MentorDashboardWorkResponse.from(result.work()))));
    }

    @GetMapping(value = "/dashboard/projects/{projectId}/cover", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Ver portada de asesoría", description = "Devuelve el JPEG del proyecto asesorado o la portada local por defecto. Si no hay una portada válida, devuelve 404.")
    public ResponseEntity<byte[]> dashboardCover(@PathVariable UUID projectId) {
        return coverResponse(dashboard.cover(projectId));
    }

    @GetMapping(value = "/dashboard/cover", produces = MediaType.IMAGE_JPEG_VALUE)
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ')")
    @Operation(summary = "Ver portada de la agenda docente", description = "Devuelve el JPEG de la agenda para el estado sin asesorías. La portada de proyectos se consulta por separado.")
    public ResponseEntity<byte[]> emptyAgendaCover() {
        return coverResponse(dashboard.emptyAgendaCover());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Void> invalidPathParameter() {
        return ResponseEntity.badRequest().build();
    }

    private ResponseEntity<byte[]> coverResponse(Optional<byte[]> cover) {
        return cover.map(bytes -> ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .cacheControl(CacheControl.noStore())
                        .header("X-Content-Type-Options", "nosniff")
                        .body(bytes))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasRole('TEACHER') and hasAuthority('PROJECT_READ')")
    @Operation(summary = "Ver mis alertas de seguimiento", description = "Lista solo proyectos donde el docente es mentor activo. Prioriza hitos vencidos, ausencia de avances durante siete días y ausencia de feedback propio durante catorce días. Ordena por gravedad y días transcurridos.")
    public ResponseEntity<ApiResponse<List<MentorAlertResponse>>> alerts(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(alerts.get(actor.id()).stream().map(MentorAlertResponse::from).toList()));
    }
}
