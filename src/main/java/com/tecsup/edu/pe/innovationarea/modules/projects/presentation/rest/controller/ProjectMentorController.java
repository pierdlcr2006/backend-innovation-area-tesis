package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AssignProjectMentorUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AssignProjectMentorRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/mentor")
@Tag(name = "Mentoría de proyectos", description = "Asignación del mentor responsable del acompañamiento del proyecto.")
public class ProjectMentorController {

    private final AssignProjectMentorUseCase assignProjectMentorUseCase;

    public ProjectMentorController(AssignProjectMentorUseCase assignProjectMentorUseCase) {
        this.assignProjectMentorUseCase = assignProjectMentorUseCase;
    }

    @PutMapping
    @PreAuthorize("hasAuthority('PROJECT_MEMBER_MANAGE')")
    @Operation(summary = "Asignar mentor", description = "Asocia un usuario activo como mentor del proyecto y registra el cambio en la línea de tiempo.")
    public ResponseEntity<ApiResponse<ProjectResponse>> assign(@PathVariable UUID projectId, @Valid @RequestBody AssignProjectMentorRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = assignProjectMentorUseCase.assignMentor(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
