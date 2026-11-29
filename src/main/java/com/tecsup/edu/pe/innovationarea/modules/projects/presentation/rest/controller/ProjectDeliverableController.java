package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableAiReview;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateDeliverableCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable.Status;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.EvaluateDeliverableRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.SubmitDeliverableRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.DeliverableEvaluationResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectDeliverableResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.DeliverableDocumentUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/deliverables")
@Tag(name = "Entregables de proyectos", description = "Entregas por hito, revisión del mentor y estados de corrección.")
public class ProjectDeliverableController {
    private final ManageDeliverablesUseCase deliverables;

    private final DeliverableDocumentUseCase documents;

    public ProjectDeliverableController(ManageDeliverablesUseCase deliverables, DeliverableDocumentUseCase documents) {
        this.deliverables = deliverables;
        this.documents = documents;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Listar entregables del proyecto", description = "Incluye hitos sin entrega. Los filtros opcionales q (nombre del hito o archivo, máximo 120 caracteres) y status (PENDING, SUBMITTED, APPROVED, CHANGES_REQUESTED) se combinan.")
    public ResponseEntity<ApiResponse<List<ProjectDeliverableResponse>>> list(@PathVariable UUID projectId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(deliverables.list(projectId, validatedQuery(query), parseStatus(status)).stream()
                .map(ProjectDeliverableResponse::from).toList()));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Paginar entregables del proyecto", description = "Página desde cero, tamaño de 1 a 50 y filtros q y status opcionales. containing permite abrir la página que contiene un entregable enlazado.")
    public ResponseEntity<ApiResponse<PageResponse<ProjectDeliverableResponse>>> listPage(@PathVariable UUID projectId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") String page,
            @RequestParam(defaultValue = "4") String size,
            @RequestParam(required = false) String containing) {
        final int pageNumber;
        final int pageSize;
        final UUID linked;
        try {
            pageNumber = Integer.parseInt(page);
            pageSize = Integer.parseInt(size);
            linked = containing == null ? null : UUID.fromString(containing);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("DELIVERABLE_PAGE_INVALID", "Parámetros de paginación inválidos");
        }
        var result = deliverables.listPage(projectId, validatedQuery(query), parseStatus(status), pageNumber, pageSize, linked);
        var content = result.content().stream().map(ProjectDeliverableResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(content, result.page(), result.size(),
                result.totalElements(), result.totalPages(), result.first(), result.last())));
    }

    private static String validatedQuery(String query) {
        if (query != null && query.length() > 120) {
            throw new BusinessException("DELIVERABLE_FILTER_INVALID", "La búsqueda admite hasta 120 caracteres");
        }
        return query;
    }

    private static Status parseStatus(String status) {
        if (status == null) return null;
        try {
            return Status.valueOf(status);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("DELIVERABLE_FILTER_INVALID", "El estado del entregable no es válido");
        }
    }

    @GetMapping("/{deliverableId}/document/{documentId}")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Descargar el archivo de la revisión actual del entregable")
    public ResponseEntity<byte[]> download(@PathVariable UUID projectId, @PathVariable UUID deliverableId,
                                            @PathVariable UUID documentId) {
        var file = documents.download(projectId, deliverableId, documentId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.name(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(file.content());
    }

    public record AiReviewResponse(DeliverableAiReview review) { }

    @PostMapping("/{deliverableId}/document/{documentId}/ai-review")
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Generar sugerencias de revisión con embeddings para el mentor activo")
    public ResponseEntity<ApiResponse<AiReviewResponse>> review(@PathVariable UUID projectId, @PathVariable UUID deliverableId,
                                                                 @PathVariable UUID documentId) {
        return ResponseEntity.ok(ApiResponse.ok(new AiReviewResponse(documents.review(projectId, deliverableId, documentId))));
    }

    @PostMapping("/{deliverableId}/submit")
    @PreAuthorize("hasAuthority('PROJECT_READ') and !hasRole('TEACHER') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Enviar un entregable", description = "Un integrante activo del proyecto o del equipo vinculado envía un documento ya registrado. Se permite el primer envío PENDING o un reenvío tras CHANGES_REQUESTED; el mentor recibe aviso.")
    public ResponseEntity<ApiResponse<ProjectDeliverableResponse>> submit(@PathVariable UUID projectId,
            @PathVariable UUID deliverableId, @Valid @RequestBody SubmitDeliverableRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectDeliverableResponse.from(
                deliverables.submit(projectId, deliverableId, request.documentId(), actor.id()))));
    }

    @PostMapping("/{deliverableId}/evaluations")
    @PreAuthorize("hasRole('TEACHER') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Evaluar un entregable con rúbrica", description = "Solo el mentor activo evalúa un entregable SUBMITTED. Debe calificar todos los criterios entre cero y su máximo; el servidor calcula totalScore sobre 10 y registra la decisión APPROVED o CHANGES_REQUESTED.")
    public ResponseEntity<ApiResponse<DeliverableEvaluationResponse>> evaluate(@PathVariable UUID projectId,
            @PathVariable UUID deliverableId, @Valid @RequestBody EvaluateDeliverableRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = deliverables.evaluate(new EvaluateDeliverableCommand(projectId, deliverableId, actor.id(),
                request.rubricId(), request.decision(), request.generalComment(),
                request.criteria().stream().map(EvaluateDeliverableRequest.CriterionScoreRequest::toDomain).toList()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(DeliverableEvaluationResponse.from(result)));
    }
}
