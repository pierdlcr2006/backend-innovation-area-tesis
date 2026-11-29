package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.DeliverableEvaluationResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@Tag(name = "Mis evaluaciones de mentoría", description = "Historial de rúbricas calificadas por el docente autenticado.")
public class MyMentorEvaluationController {
    private final ManageDeliverablesUseCase deliverables;

    public MyMentorEvaluationController(ManageDeliverablesUseCase deliverables) {
        this.deliverables = deliverables;
    }

    @GetMapping("/v1/mentors/me/evaluations")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Ver mis evaluaciones", description = "Historial paginado solo de evaluaciones creadas por el docente autenticado. projectId es un filtro opcional; page inicia en cero y size admite de 1 a 100.")
    public ResponseEntity<ApiResponse<PageResponse<DeliverableEvaluationResponse>>> mine(
            @RequestParam(required = false) UUID projectId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = deliverables.myEvaluations(actor.id(), projectId, page, size);
        var content = result.content().stream().map(DeliverableEvaluationResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(content, result.page(), result.size(),
                result.totalElements(), result.totalPages(), page == 0, page >= result.totalPages() - 1)));
    }
}
