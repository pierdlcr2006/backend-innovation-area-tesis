package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectRubricResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@Tag(name = "Rúbricas de entregables", description = "Criterios y pesos vigentes para la evaluación de entregables.")
public class ProjectRubricController {
    private final ManageDeliverablesUseCase deliverables;

    public ProjectRubricController(ManageDeliverablesUseCase deliverables) {
        this.deliverables = deliverables;
    }

    @GetMapping("/v1/rubrics/{rubricId}")
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Consultar rúbrica", description = "Devuelve nombre, criterios, peso porcentual y nota máxima. El rubricId se obtiene del listado de entregables; la nota ponderada siempre se calcula en el servidor.")
    public ResponseEntity<ApiResponse<ProjectRubricResponse>> get(@PathVariable UUID rubricId) {
        return ResponseEntity.ok(ApiResponse.ok(ProjectRubricResponse.from(deliverables.rubric(rubricId))));
    }
}
