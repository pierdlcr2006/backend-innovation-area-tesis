package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.ChangeRoleStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.CreateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DeleteRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRolePermissionsCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.PermissionResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.ChangeRoleStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.CreateRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.UpdateRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.UpdateRolePermissionsRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.PermissionResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.RoleSummaryResponse;

import java.util.UUID;
import java.util.stream.Collectors;

public final class AccessRestMapper {

    private AccessRestMapper() {
    }

    public static PermissionResponse toResponse(PermissionResult result) {
        return new PermissionResponse(result.code(), result.module(), result.description());
    }

    public static RoleSummaryResponse toResponse(RoleSummaryResult result) {
        return new RoleSummaryResponse(result.code(), result.name(), result.description(), result.active());
    }

    public static RoleResponse toResponse(RoleResult result) {
        return new RoleResponse(
                result.code(),
                result.name(),
                result.description(),
                result.active(),
                result.permissions().stream()
                        .map(AccessRestMapper::toResponse)
                        .collect(Collectors.toCollection(java.util.LinkedHashSet::new))
        );
    }

    public static UpdateRolePermissionsCommand toCommand(String roleCode, UpdateRolePermissionsRequest request, UUID actorId) {
        return new UpdateRolePermissionsCommand(roleCode, request.permissions(), actorId);
    }

    public static CreateRoleCommand toCommand(CreateRoleRequest request, UUID actorId) {
        return new CreateRoleCommand(request.code(), request.name(), request.description(), request.permissions(), actorId);
    }

    public static UpdateRoleCommand toCommand(String roleCode, UpdateRoleRequest request, UUID actorId) {
        return new UpdateRoleCommand(roleCode, request.name(), request.description(), actorId);
    }

    public static ChangeRoleStatusCommand toCommand(String roleCode, ChangeRoleStatusRequest request, UUID actorId) {
        return new ChangeRoleStatusCommand(roleCode, request.active(), actorId);
    }

    public static DeleteRoleCommand toDeleteCommand(String roleCode, UUID actorId) {
        return new DeleteRoleCommand(roleCode, actorId);
    }
}
