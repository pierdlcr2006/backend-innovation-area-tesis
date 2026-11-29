package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ChangeProjectStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.DeleteProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UpdateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.ChangeProjectStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorDashboardCoverPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ValidationException;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects")
@Tag(name = "Proyectos de innovación", description = "Registro, consulta y seguimiento del ciclo de vida de los proyectos de innovación.")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ChangeProjectStatusUseCase changeProjectStatusUseCase;
    private final GetProjectUseCase getProjectUseCase;
    private final SearchProjectsUseCase searchProjectsUseCase;

    public ProjectController(CreateProjectUseCase createProjectUseCase, UpdateProjectUseCase updateProjectUseCase, DeleteProjectUseCase deleteProjectUseCase, ChangeProjectStatusUseCase changeProjectStatusUseCase, GetProjectUseCase getProjectUseCase, SearchProjectsUseCase searchProjectsUseCase, MentorDashboardCoverPort covers) {
        this.createProjectUseCase = createProjectUseCase;
        this.updateProjectUseCase = updateProjectUseCase;
        this.deleteProjectUseCase = deleteProjectUseCase;
        this.changeProjectStatusUseCase = changeProjectStatusUseCase;
        this.getProjectUseCase = getProjectUseCase;
        this.searchProjectsUseCase = searchProjectsUseCase;
        this.covers = covers;
    }

    private final MentorDashboardCoverPort covers;

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Buscar proyectos", description = "Devuelve una página de proyectos. Para Estudiante se limita a sus proyectos y equipos activos. Para el rol docente el filtro de mentor se fija al usuario autenticado y solo incluye mentorías activas; no puede consultar proyectos ajenos. Permite combinar texto, estado, línea de innovación, sede, carrera, integrantes, etiquetas y fechas; sort usa campo,dirección (por ejemplo updatedAt,desc).")
    public ResponseEntity<ApiResponse<PageResponse<ProjectSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String innovationLineCode,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) UUID ownerId,
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) UUID mentorId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableOn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        UUID scopedMentorId = actor != null && actor.roles().contains("TEACHER") && !actor.permissions().contains("PROJECT_APPROVE")
                ? actor.id() : mentorId;
        boolean student = actor != null && actor.roles().contains("STUDENT")
                && !actor.roles().contains("TEACHER") && !actor.permissions().contains("PROJECT_APPROVE");
        UUID scopedMemberId = student ? actor.id() : memberId;
        var result = searchProjectsUseCase.search(ProjectRestMapper.toQuery(search, status, innovationLineCode, campusCode, careerCode, ownerId, scopedMemberId, scopedMentorId, tag, startFrom, endTo, availableOn, createdFrom, createdTo, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_CREATE') and !hasRole('TEACHER')")
    @Operation(summary = "Crear proyecto", description = "Crea un proyecto en estado DRAFT y registra al usuario autenticado como propietario. La línea de innovación y la sede deben existir.")
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createProjectUseCase.create(ProjectRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @GetMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Ver detalle del proyecto", description = "Incluye integrantes, cronograma, entregables, evaluaciones, comentarios, indicadores y línea de tiempo.")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(@PathVariable UUID projectId) {
        var result = getProjectUseCase.getById(projectId);
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, value = "/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_UPDATE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Modificar proyecto", description = "Actualiza los datos generales de un proyecto propio o bajo coordinación. No permite dejar hitos existentes fuera de las nuevas fechas.")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(@PathVariable UUID projectId, @Valid @RequestBody UpdateProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateProjectUseCase.update(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_CREATE') and !hasRole('TEACHER')")
    @Operation(summary = "Registrar proyecto con portada", description = "Recibe las partes project (JSON) y cover (JPEG de hasta 2 MB).")
    @Transactional
    public ResponseEntity<ApiResponse<ProjectResponse>> createWithCover(
            @Valid @RequestPart("project") CreateProjectRequest request,
            @RequestPart("cover") MultipartFile cover, @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = validateCover(cover);
        var response = create(request, actor);
        covers.writeProject(response.getBody().data().id(), jpeg);
        return response;
    }

    @PutMapping(value = "/{projectId}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_UPDATE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Modificar proyecto con portada")
    @Transactional
    public ResponseEntity<ApiResponse<ProjectResponse>> updateWithCover(@PathVariable UUID projectId,
            @Valid @RequestPart("project") UpdateProjectRequest request,
            @RequestPart("cover") MultipartFile cover, @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = validateCover(cover);
        var response = update(projectId, request, actor);
        covers.writeProject(projectId, jpeg);
        return response;
    }

    @GetMapping("/{projectId}/cover")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Ver portada del proyecto", description = "Devuelve JPEG o 204 si el proyecto no tiene portada.")
    public ResponseEntity<byte[]> getCover(@PathVariable UUID projectId) {
        return covers.readProject(projectId)
                .map(bytes -> ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(bytes))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private byte[] validateCover(MultipartFile cover) {
        if (!cover.isEmpty() && cover.getSize() <= 2 * 1024 * 1024) {
            try (var stream = ImageIO.createImageInputStream(cover.getInputStream())) {
                var readers = ImageIO.getImageReaders(stream);
                if (readers.hasNext()) {
                    var reader = readers.next();
                    try {
                        reader.setInput(stream);
                        if ("JPEG".equals(reader.getFormatName())
                                && (long) reader.getWidth(0) * reader.getHeight(0) <= 16_000_000
                                && reader.read(0) != null) {
                            return cover.getBytes();
                        }
                    } finally {
                        reader.dispose();
                    }
                }
            } catch (IOException ignored) {
                // Los archivos ilegibles se reportan como errores de validación.
            }
        }
        throw new ValidationException("INVALID_PROJECT_COVER", "La portada debe ser un JPEG válido de hasta 2 MB y 16 megapíxeles.");
    }

    @DeleteMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_DELETE')")
    @Operation(summary = "Eliminar proyecto lógicamente", description = "Marca el proyecto como eliminado y conserva su trazabilidad para auditoría.")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        deleteProjectUseCase.delete(ProjectRestMapper.toDeleteCommand(projectId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/{projectId:[0-9a-fA-F\\-]{36}}/status")
    @PreAuthorize("@projectAccess.canChangeStatus(#projectId, #request.status(), authentication)")
    @Operation(summary = "Cambiar estado del proyecto", description = "Aplica las transiciones permitidas. Enviar o devolver a borrador requiere ser propietario; revisión, aprobación, rechazo y archivo requieren el permiso correspondiente. Rechazar exige un motivo.")
    public ResponseEntity<ApiResponse<ProjectResponse>> changeStatus(@PathVariable UUID projectId, @Valid @RequestBody ChangeProjectStatusRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeProjectStatusUseCase.changeStatus(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
