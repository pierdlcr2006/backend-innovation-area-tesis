package com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.PermissionResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public final class AccessApplicationMapper {

    private AccessApplicationMapper() {
    }

    public static RoleSummaryResult toSummaryResult(Role role) {
        return new RoleSummaryResult(role.code().value(), role.name(), role.description(), role.active());
    }

    public static RoleResult toResult(Role role) {
        return new RoleResult(
                role.code().value(),
                role.name(),
                role.description(),
                role.active(),
                role.permissions().stream()
                        .filter(Permission::active)
                        .sorted(Comparator.comparing(Permission::module).thenComparing(permission -> permission.code().value()))
                        .map(AccessApplicationMapper::toPermissionResult)
                        .collect(Collectors.toCollection(LinkedHashSet::new))
        );
    }

    public static PermissionResult toPermissionResult(Permission permission) {
        return new PermissionResult(permission.code().value(), permission.module(), permission.description());
    }
}
