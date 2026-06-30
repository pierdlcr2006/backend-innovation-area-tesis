package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.AssignRoleToUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.RemoveRoleFromUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.AssignRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.RoleSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.UserRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/v1/users/{userId:[0-9a-fA-F\\-]{36}}/roles")
@Tag(name = "Roles de Usuario", description = "Asignacion, listado y remocion de roles para usuarios institucionales.")
public class UserRoleController {

    private final GetUserUseCase getUserUseCase;
    private final AssignRoleToUserUseCase assignRoleToUserUseCase;
    private final RemoveRoleFromUserUseCase removeRoleFromUserUseCase;

    public UserRoleController(GetUserUseCase getUserUseCase, AssignRoleToUserUseCase assignRoleToUserUseCase, RemoveRoleFromUserUseCase removeRoleFromUserUseCase) {
        this.getUserUseCase = getUserUseCase;
        this.assignRoleToUserUseCase = assignRoleToUserUseCase;
        this.removeRoleFromUserUseCase = removeRoleFromUserUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER_READ','ROLE_READ')")
    @Operation(
            summary = "Listar roles del usuario",
            description = "Devuelve los roles actualmente asociados al usuario institucional. Se usa para paneles de administracion y control RBAC."
    )
    public ResponseEntity<ApiResponse<Set<RoleSummaryResponse>>> roles(@PathVariable UUID userId) {
        UserResponse user = UserRestMapper.toResponse(getUserUseCase.getById(userId));
        return ResponseEntity.ok(ApiResponse.ok(user.roles()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(
            summary = "Asignar rol a usuario",
            description = "Asocia un rol existente al usuario. Los permisos efectivos del usuario se calculan desde sus roles activos."
    )
    public ResponseEntity<ApiResponse<UserResponse>> assign(@PathVariable UUID userId, @Valid @RequestBody AssignRoleRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = assignRoleToUserUseCase.assignRole(UserRestMapper.toCommand(userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{roleCode}")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(
            summary = "Remover rol de usuario",
            description = "Remueve un rol del usuario. La operacion se rechaza si ese rol es el ultimo rol activo de un usuario ACTIVE, para evitar usuarios activos sin permisos base."
    )
    public ResponseEntity<ApiResponse<UserResponse>> remove(@PathVariable UUID userId, @PathVariable String roleCode, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = removeRoleFromUserUseCase.removeRole(UserRestMapper.toRemoveRoleCommand(userId, roleCode, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }
}
