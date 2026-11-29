package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ScheduleMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.ScheduleMentorSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateMentorSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import java.nio.charset.StandardCharsets;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security.ProjectAccess;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Tag(name = "Sesiones de asesoría", description = "Agenda y actas de las sesiones entre el mentor y el equipo del proyecto.")
public class MentorSessionController {
    private final ManageMentorSessionsUseCase sessions;

    private final ProjectAccess projectAccess;

    public MentorSessionController(ManageMentorSessionsUseCase sessions, ProjectAccess projectAccess) {
        this.projectAccess = projectAccess;
        this.sessions = sessions;
    }

    @PostMapping("/v1/projects/{projectId}/sessions")
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Agendar una sesión de asesoría", description = "Solo el mentor activo puede agendar una sesión futura de 15 a 240 minutos. Se impiden cruces con sus otras sesiones y se notifica al equipo.")
    public ResponseEntity<ApiResponse<MentorSessionResponse>> schedule(@PathVariable UUID projectId,
            @Valid @RequestBody ScheduleMentorSessionRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = sessions.schedule(new ScheduleMentorSessionCommand(projectId, actor.id(), request.startsAt(),
                request.durationMinutes(), request.modality(), request.meetingUrl(), request.agenda()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(MentorSessionResponse.from(result)));
    }

    @GetMapping("/v1/projects/{projectId}/sessions")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Listar sesiones del proyecto", description = "El mentor activo, integrantes activos del proyecto o del equipo vinculado y coordinadores pueden ver el calendario y las actas.")
    public ResponseEntity<ApiResponse<List<MentorSessionResponse>>> byProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.ok(sessions.listByProject(projectId).stream()
                .map(MentorSessionResponse::from).toList()));
    }

    @GetMapping("/v1/mentoring/sessions/{sessionId}")
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Abrir sesión de asesoría desde un aviso",
            description = "Aplica el mismo acceso por proyecto que el listado de sesiones.")
    public ResponseEntity<ApiResponse<SessionRowResponse>> detail(@PathVariable UUID sessionId,
            Authentication authentication) {
        return sessions.findSession(sessionId)
                .filter(row -> projectAccess.canViewSession(row.session().projectId(), authentication))
                .map(row -> ResponseEntity.ok(ApiResponse.ok(new SessionRowResponse(
                        MentorSessionResponse.from(row.session()), row.projectName()))))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/v1/mentors/me/sessions")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Ver mis sesiones de mentoría", description = "Devuelve únicamente las sesiones del docente autenticado. Los filtros from (inclusive) y to (exclusivo) son fechas-hora ISO 8601 en UTC.")
    public ResponseEntity<ApiResponse<List<MentorSessionResponse>>> mine(@RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to, @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(sessions.listMine(actor.id(), from, to).stream()
                .map(MentorSessionResponse::from).toList()));
    }

    public record SessionRowResponse(MentorSessionResponse session, String projectName) { }

    @GetMapping("/v1/mentors/me/sessions/page")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Paginar la agenda de mentoría", description = "Consulta sesiones propias por proyecto o tema, estado operativo e intervalo UTC. containing ubica una sesión enlazada.")
    public ResponseEntity<ApiResponse<PageResponse<SessionRowResponse>>> pageMine(
            @AuthenticationPrincipal AuthenticatedUser actor, @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to, @RequestParam(required = false) String q,
            @RequestParam(required = false) ManageMentorSessionsUseCase.Filter status,
            @RequestParam(required = false) UUID containing, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = sessions.pageMine(actor.id(), from, to, q, status, containing, page, size);
        var content = result.content().stream()
                .map(row -> new SessionRowResponse(MentorSessionResponse.from(row.session()), row.projectName())).toList();
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(content, result.page(), result.size(), result.totalElements(),
                result.totalPages(), result.first(), result.last())));
    }

    @GetMapping("/v1/projects/{projectId}/sessions/{sessionId}/minutes-file")
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Descargar el archivo de acta de una sesión propia")
    public ResponseEntity<byte[]> downloadMinutes(@PathVariable UUID projectId, @PathVariable UUID sessionId,
                                                    @AuthenticationPrincipal AuthenticatedUser actor) {
        var file = sessions.downloadMinutes(projectId, sessionId, actor.id());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(file.content());
    }

    @PatchMapping("/v1/projects/{projectId}/sessions/{sessionId}")
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Actualizar o cerrar una sesión", description = "Solo el mentor que la agendó puede reprogramar, cancelar o finalizar una sesión programada. DONE requiere acta; se pueden registrar asistentes y acuerdos.")
    public ResponseEntity<ApiResponse<MentorSessionResponse>> update(@PathVariable UUID projectId,
            @PathVariable UUID sessionId, @Valid @RequestBody UpdateMentorSessionRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = sessions.update(new UpdateMentorSessionCommand(projectId, sessionId, actor.id(), request.startsAt(),
                request.durationMinutes(), request.modality(), request.meetingUrl(), request.agenda(), request.status(),
                request.attendeeIds(), request.minutesText(), request.agreements(),
                request.attendeeNotes(), request.commitments(), request.followUpDate()));
        return ResponseEntity.ok(ApiResponse.ok(MentorSessionResponse.from(result)));
    }

    @PostMapping(value = "/v1/projects/{projectId}/sessions/{sessionId}/minutes-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Adjuntar archivo del acta", description = "Solo el mentor activo puede cargar un archivo permitido (PDF, imagen, DOCX, XLSX o ZIP) una vez si la sesión está programada o realizada. El documento queda visible en el proyecto y su ID se devuelve en minutesDocumentId.")
    public ResponseEntity<ApiResponse<MentorSessionResponse>> uploadMinutes(@PathVariable UUID projectId,
            @PathVariable UUID sessionId, @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = sessions.uploadMinutes(sessionId, ProjectRestMapper.toCommand(projectId, file, "REPORT", actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(MentorSessionResponse.from(result)));
    }
}
