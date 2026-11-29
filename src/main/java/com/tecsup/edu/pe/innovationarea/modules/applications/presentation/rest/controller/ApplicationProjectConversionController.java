package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase.ConvertApplicationToProjectService;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/applications/{applicationId}/project")
public class ApplicationProjectConversionController {
    private final ConvertApplicationToProjectService conversion;

    public ApplicationProjectConversionController(ConvertApplicationToProjectService conversion) {
        this.conversion = conversion;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and !hasRole('TEACHER') and (hasAuthority('APPLICATION_REVIEW') or (hasRole('STUDENT') and hasAuthority('APPLICATION_READ_OWN')))")
    @Operation(summary = "Consultar el proyecto vinculado a una postulación")
    public ApiResponse<ConversionResponse> get(@PathVariable UUID applicationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        UUID projectId = actor.permissions().contains("APPLICATION_REVIEW")
                ? conversion.getProjectId(applicationId) : conversion.getOwnProjectId(applicationId, actor.id());
        return ApiResponse.ok(new ConversionResponse(projectId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APPLICATION_CONVERT_TO_PROJECT') and hasAuthority('PROJECT_CREATE') and !hasRole('TEACHER')")
    @Operation(summary = "Convertir una postulación aceptada en proyecto",
            description = "Crea un borrador con los integrantes de la postulación. Repetir la solicitud devuelve el mismo proyecto.")
    public ApiResponse<ConversionResponse> convert(@PathVariable UUID applicationId,
                                                   @Valid @RequestBody CreateProjectRequest request,
                                                   @AuthenticationPrincipal AuthenticatedUser actor) {
        return ApiResponse.ok(new ConversionResponse(conversion.convert(applicationId,
                ProjectRestMapper.toCommand(request, actor.id()))));
    }

    public record ConversionResponse(UUID projectId) {}
}
