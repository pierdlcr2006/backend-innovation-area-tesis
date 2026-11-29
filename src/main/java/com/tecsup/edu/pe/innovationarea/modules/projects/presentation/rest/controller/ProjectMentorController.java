package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort.MentorCandidate;
import java.util.List;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AssignProjectMentorUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RespondMentorAssignmentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AssignProjectMentorRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.MentorAssignmentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/mentor")
@Tag(name = "Mentoría de proyectos", description = "Asignación del mentor responsable del acompañamiento del proyecto.")
public class ProjectMentorController {

    private final AssignProjectMentorUseCase assignProjectMentorUseCase;
    private final RespondMentorAssignmentUseCase respondMentorAssignmentUseCase;

    public ProjectMentorController(AssignProjectMentorUseCase assignProjectMentorUseCase,
                                   RespondMentorAssignmentUseCase respondMentorAssignmentUseCase) {
        this.assignProjectMentorUseCase = assignProjectMentorUseCase;
        this.respondMentorAssignmentUseCase = respondMentorAssignmentUseCase;
    }

    @GetMapping("/candidates")
    @PreAuthorize("hasAuthority('PROJECT_MEMBER_MANAGE') and hasAnyRole('ADMIN', 'INNOVATION_ADMIN')")
    @Operation(summary = "Buscar docentes activos para una invitación de mentoría")
    public ResponseEntity<ApiResponse<List<MentorCandidate>>> candidates(@PathVariable UUID projectId,
                                                                        @RequestParam(defaultValue = "") String search) {
        return ResponseEntity.ok(ApiResponse.ok(assignProjectMentorUseCase.searchCandidates(projectId, search)));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('PROJECT_MEMBER_MANAGE') and !hasRole('TEACHER')")
    @Operation(summary = "Invitar a un docente como mentor", description = "Crea una asignación PENDING para un docente activo. No le concede acceso al proyecto hasta que la acepte; solo puede haber una invitación pendiente por proyecto.")
    public ResponseEntity<ApiResponse<MentorAssignmentResponse>> assign(@PathVariable UUID projectId, @Valid @RequestBody AssignProjectMentorRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = assignProjectMentorUseCase.assignMentor(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(MentorAssignmentResponse.from(result)));
    }

    @PostMapping("/accept")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Aceptar una mentoría", description = "Solo el docente invitado puede aceptar la asignación pendiente. Desde ese momento figura como mentor activo y puede consultar y acompañar el proyecto.")
    public ResponseEntity<ApiResponse<MentorAssignmentResponse>> accept(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(MentorAssignmentResponse.from(
                respondMentorAssignmentUseCase.respond(projectId, actor.id(), true))));
    }

    @PostMapping("/reject")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Rechazar una mentoría", description = "Solo el docente invitado puede rechazar su asignación pendiente. No se le concederá acceso al proyecto.")
    public ResponseEntity<ApiResponse<MentorAssignmentResponse>> reject(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(MentorAssignmentResponse.from(
                respondMentorAssignmentUseCase.respond(projectId, actor.id(), false))));
    }
}
