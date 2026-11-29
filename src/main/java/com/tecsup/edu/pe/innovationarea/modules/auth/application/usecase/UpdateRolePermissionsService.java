package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRolePermissionsCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.UpdateRolePermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PermissionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.PermissionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RolePermissionUpdateNotAllowedException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UpdateRolePermissionsService implements UpdateRolePermissionsUseCase {

    private static final String ADMIN = "ADMIN";

    private final RoleRepositoryPort roleRepository;
    private final PermissionRepositoryPort permissionRepository;
    private final AccessAuditPort accessAudit;
    private final RoleSessionRevocationService roleSessionRevocationService;

    public UpdateRolePermissionsService(RoleRepositoryPort roleRepository, PermissionRepositoryPort permissionRepository, AccessAuditPort accessAudit, RoleSessionRevocationService roleSessionRevocationService) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.accessAudit = accessAudit;
        this.roleSessionRevocationService = roleSessionRevocationService;
    }

    @Override
    @Transactional
    public RoleResult updatePermissions(UpdateRolePermissionsCommand command) {
        RoleCode roleCode = new RoleCode(command.roleCode());
        if (ADMIN.equals(roleCode.value())) {
            throw new RolePermissionUpdateNotAllowedException("ADMIN permissions cannot be modified from the API");
        }
        roleRepository.findByCode(roleCode)
                .filter(role -> role.active())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));

        Set<PermissionCode> permissionCodes = normalizePermissions(command.permissions());
        if ("INNOVATION_ADMIN".equals(roleCode.value()) && permissionCodes.stream()
                .map(PermissionCode::value).anyMatch(code -> code.startsWith("USER_") || code.startsWith("ROLE_"))) {
            throw new RolePermissionUpdateNotAllowedException("Innovation administrators cannot manage users or roles");
        }
        if ("GUEST".equals(roleCode.value()) && !permissionCodes.equals(Set.of(new PermissionCode("EVENT_CATALOG_READ")))) {
            throw new RolePermissionUpdateNotAllowedException("Guest access is limited to the public event catalog");
        }
        Set<PermissionCode> existingCodes = permissionRepository.findAllActiveByCodes(permissionCodes).stream()
                .map(permission -> permission.code())
                .collect(Collectors.toSet());
        for (PermissionCode permissionCode : permissionCodes) {
            if (!existingCodes.contains(permissionCode)) {
                throw new PermissionNotFoundException(permissionCode.value());
            }
        }

        var updated = roleRepository.replacePermissions(roleCode, permissionCodes);
        accessAudit.recordRolePermissionsUpdated(
                roleCode.value(),
                permissionCodes.stream().map(PermissionCode::value).collect(Collectors.toCollection(LinkedHashSet::new)),
                command.actorId()
        );
        roleSessionRevocationService.revokeActiveSessionsByRole(roleCode);
        return AccessApplicationMapper.toResult(updated);
    }

    private Set<PermissionCode> normalizePermissions(Set<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            throw new RolePermissionUpdateNotAllowedException("A role must have at least one permission");
        }
        Set<PermissionCode> normalized = permissions.stream()
                .filter(Objects::nonNull)
                .map(PermissionCode::new)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (normalized.isEmpty()) {
            throw new RolePermissionUpdateNotAllowedException("A role must have at least one permission");
        }
        return normalized;
    }
}
