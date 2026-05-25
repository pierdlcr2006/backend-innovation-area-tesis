package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListPermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListRolesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.UpdateRolePermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.UpdateRolePermissionsRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.PermissionResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper.AccessRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/access")
@Tag(name = "Access Management", description = "RBAC roles and permissions endpoints.")
public class AccessController {

    private final ListPermissionsUseCase listPermissionsUseCase;
    private final ListRolesUseCase listRolesUseCase;
    private final GetRoleUseCase getRoleUseCase;
    private final UpdateRolePermissionsUseCase updateRolePermissionsUseCase;

    public AccessController(ListPermissionsUseCase listPermissionsUseCase, ListRolesUseCase listRolesUseCase, GetRoleUseCase getRoleUseCase, UpdateRolePermissionsUseCase updateRolePermissionsUseCase) {
        this.listPermissionsUseCase = listPermissionsUseCase;
        this.listRolesUseCase = listRolesUseCase;
        this.getRoleUseCase = getRoleUseCase;
        this.updateRolePermissionsUseCase = updateRolePermissionsUseCase;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "List active permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> permissions() {
        List<PermissionResponse> permissions = listPermissionsUseCase.listActivePermissions().stream()
                .map(AccessRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(permissions));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "List active roles")
    public ResponseEntity<ApiResponse<List<RoleSummaryResponse>>> roles() {
        List<RoleSummaryResponse> roles = listRolesUseCase.listActiveRoles().stream()
                .map(AccessRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(roles));
    }

    @GetMapping("/roles/{roleCode}")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "Get role with assigned permissions")
    public ResponseEntity<ApiResponse<RoleResponse>> role(@PathVariable String roleCode) {
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(getRoleUseCase.getByCode(roleCode))));
    }

    @PutMapping("/roles/{roleCode}/permissions")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Replace assigned permissions for a role")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRolePermissions(@PathVariable String roleCode, @Valid @RequestBody UpdateRolePermissionsRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateRolePermissionsUseCase.updatePermissions(AccessRestMapper.toCommand(roleCode, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }
}
