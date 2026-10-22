package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateDeliverableCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.EvaluateDeliverableRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.SubmitDeliverableRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.DeliverableEvaluationResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectDeliverableResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

    public ProjectDeliverableController(ManageDeliverablesUseCase deliverables) {
        this.deliverables = deliverables;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewSession(#projectId, authentication)")
    @Operation(summary = "Listar entregables del proyecto", description = "Devuelve un entregable por cada hito, incluso si todavía está PENDING. id coincide con stageId; incluye la fecha del hito, documento y rúbrica aplicable.")
    public ResponseEntity<ApiResponse<List<ProjectDeliverableResponse>>> list(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.ok(deliverables.list(projectId).stream()
                .map(ProjectDeliverableResponse::from).toList()));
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
