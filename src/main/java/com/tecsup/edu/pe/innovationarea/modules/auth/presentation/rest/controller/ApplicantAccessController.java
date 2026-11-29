package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase.ApplicantAccessService;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.ApplicantAccessRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/v1/applicant-access")
public class ApplicantAccessController {
    private final ApplicantAccessService access;

    public ApplicantAccessController(ApplicantAccessService access) {
        this.access = access;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('GUEST', 'APPLICANT')")
    @Operation(summary = "Consultar mi solicitud de acceso como postulante")
    public ApiResponse<ApplicantAccessRequest> mine(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(access.getMine(user.id()));
    }

    @PostMapping("/me")
    @PreAuthorize("hasRole('GUEST') and !hasAnyRole('APPLICANT', 'ADMIN', 'INNOVATION_ADMIN', 'TEACHER', 'STUDENT')")
    @Operation(summary = "Solicitar acceso como postulante")
    public ApiResponse<ApplicantAccessRequest> request(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(access.request(user.id()));
    }

    @GetMapping("/requests")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Listar solicitudes pendientes para Administrador")
    public ApiResponse<PageResponse<ApplicantAccessRequest>> pending(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.clamp(size, 1, 100);
        var result = access.pending(safePage, safeSize);
        int pages = (int) Math.ceil((double) result.total() / safeSize);
        return ApiResponse.ok(new PageResponse<>(result.items(), safePage, safeSize, result.total(), pages,
                safePage == 0, safePage >= pages - 1));
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Aprobar una solicitud y asignar el rol Postulante")
    public ApiResponse<ApplicantAccessRequest> approve(@PathVariable UUID id,
                                                        @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(access.approve(id, user.id()));
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Rechazar una solicitud con un motivo visible para el invitado")
    public ApiResponse<ApplicantAccessRequest> reject(@PathVariable UUID id, @Valid @RequestBody Rejection input,
                                                       @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.ok(access.reject(id, user.id(), input.reason()));
    }

    public record Rejection(@NotBlank @Size(max = 500) String reason) {}
}
