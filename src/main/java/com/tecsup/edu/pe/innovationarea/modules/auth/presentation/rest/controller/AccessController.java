package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ChangeRoleStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.CreateRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.DeleteRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListPermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListRolesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.UpdateRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.UpdateRolePermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.ChangeRoleStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.CreateRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.UpdateRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.UpdateRolePermissionsRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.PermissionResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper.AccessRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/access")
@Tag(name = "Gestion de Accesos", description = "Endpoints RBAC para administrar roles y permisos institucionales.")
public class AccessController {

    private final ListPermissionsUseCase listPermissionsUseCase;
    private final ListRolesUseCase listRolesUseCase;
    private final GetRoleUseCase getRoleUseCase;
    private final CreateRoleUseCase createRoleUseCase;
    private final UpdateRoleUseCase updateRoleUseCase;
    private final ChangeRoleStatusUseCase changeRoleStatusUseCase;
    private final DeleteRoleUseCase deleteRoleUseCase;
    private final UpdateRolePermissionsUseCase updateRolePermissionsUseCase;

    public AccessController(ListPermissionsUseCase listPermissionsUseCase, ListRolesUseCase listRolesUseCase, GetRoleUseCase getRoleUseCase, CreateRoleUseCase createRoleUseCase, UpdateRoleUseCase updateRoleUseCase, ChangeRoleStatusUseCase changeRoleStatusUseCase, DeleteRoleUseCase deleteRoleUseCase, UpdateRolePermissionsUseCase updateRolePermissionsUseCase) {
        this.listPermissionsUseCase = listPermissionsUseCase;
        this.listRolesUseCase = listRolesUseCase;
        this.getRoleUseCase = getRoleUseCase;
        this.createRoleUseCase = createRoleUseCase;
        this.updateRoleUseCase = updateRoleUseCase;
        this.changeRoleStatusUseCase = changeRoleStatusUseCase;
        this.deleteRoleUseCase = deleteRoleUseCase;
        this.updateRolePermissionsUseCase = updateRolePermissionsUseCase;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "Listar permisos activos", description = "Devuelve el catalogo de permisos activos disponibles para asignar a roles.")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> permissions() {
        List<PermissionResponse> permissions = listPermissionsUseCase.listActivePermissions().stream()
                .map(AccessRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(permissions));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "Listar roles activos", description = "Devuelve los roles activos para poblar opciones administrativas del frontend.")
    public ResponseEntity<ApiResponse<List<RoleSummaryResponse>>> roles() {
        List<RoleSummaryResponse> roles = listRolesUseCase.listActiveRoles().stream()
                .map(AccessRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(roles));
    }

    @GetMapping("/roles/{roleCode}")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "Obtener rol con permisos", description = "Devuelve el detalle de un rol activo junto con sus permisos asignados.")
    public ResponseEntity<ApiResponse<RoleResponse>> role(@PathVariable String roleCode) {
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(getRoleUseCase.getByCode(roleCode))));
    }

    @PostMapping("/roles")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Crear rol institucional", description = "Crea un rol activo y le asigna permisos existentes. El codigo del rol debe ser unico.")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody CreateRoleRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createRoleUseCase.create(AccessRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }

    @PutMapping("/roles/{roleCode}")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Editar datos de un rol", description = "Actualiza nombre y descripcion de un rol activo. El codigo del rol no se modifica.")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(@PathVariable String roleCode, @Valid @RequestBody UpdateRoleRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateRoleUseCase.update(AccessRestMapper.toCommand(roleCode, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }

    @PatchMapping("/roles/{roleCode}/status")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Activar o desactivar rol", description = "Cambia el estado operativo de un rol. No permite desactivar SUPER_ADMIN ni dejar usuarios activos sin rol efectivo.")
    public ResponseEntity<ApiResponse<RoleResponse>> changeRoleStatus(@PathVariable String roleCode, @Valid @RequestBody ChangeRoleStatusRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeRoleStatusUseCase.changeStatus(AccessRestMapper.toCommand(roleCode, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }

    @DeleteMapping("/roles/{roleCode}")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Eliminar rol logicamente", description = "Realiza borrado logico desactivando el rol. No elimina relaciones historicas ni permite dejar usuarios activos sin rol.")
    public ResponseEntity<ApiResponse<RoleResponse>> deleteRole(@PathVariable String roleCode, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = deleteRoleUseCase.delete(AccessRestMapper.toDeleteCommand(roleCode, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }

    @PutMapping("/roles/{roleCode}/permissions")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    @Operation(summary = "Reemplazar permisos de un rol", description = "Reemplaza completamente los permisos asignados a un rol activo. SUPER_ADMIN no puede modificarse por API.")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRolePermissions(@PathVariable String roleCode, @Valid @RequestBody UpdateRolePermissionsRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateRolePermissionsUseCase.updatePermissions(AccessRestMapper.toCommand(roleCode, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(AccessRestMapper.toResponse(result)));
    }
}
