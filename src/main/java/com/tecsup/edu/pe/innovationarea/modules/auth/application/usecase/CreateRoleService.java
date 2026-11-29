package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.CreateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.CreateRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PermissionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.PermissionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleUpdateNotAllowedException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CreateRoleService implements CreateRoleUseCase {

    private final RoleRepositoryPort roleRepository;
    private final PermissionRepositoryPort permissionRepository;
    private final AccessAuditPort accessAudit;

    public CreateRoleService(RoleRepositoryPort roleRepository, PermissionRepositoryPort permissionRepository, AccessAuditPort accessAudit) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.accessAudit = accessAudit;
    }

    @Override
    @Transactional
    public RoleResult create(CreateRoleCommand command) {
        RoleCode roleCode = new RoleCode(command.code());
        if (Set.of("SUPER_ADMIN", "INNOVATION_COORDINATOR").contains(roleCode.value())) {
            throw new RoleUpdateNotAllowedException("This role code has been retired");
        }
        if (roleRepository.existsByCode(roleCode)) {
            throw new RoleAlreadyExistsException(roleCode.value());
        }

        Set<PermissionCode> permissionCodes = validatePermissions(command.permissions());
        Role created = roleRepository.save(Role.create(roleCode, command.name(), command.description()), permissionCodes);
        accessAudit.recordRoleCreated(
                roleCode.value(),
                permissionCodes.stream().map(PermissionCode::value).collect(Collectors.toCollection(LinkedHashSet::new)),
                command.actorId()
        );
        return AccessApplicationMapper.toResult(created);
    }

    private Set<PermissionCode> validatePermissions(Set<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            throw new RoleUpdateNotAllowedException("A role must have at least one permission");
        }
        Set<PermissionCode> permissionCodes = permissions.stream()
                .filter(Objects::nonNull)
                .map(PermissionCode::new)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (permissionCodes.isEmpty()) {
            throw new RoleUpdateNotAllowedException("A role must have at least one permission");
        }
        Set<PermissionCode> existingCodes = permissionRepository.findAllActiveByCodes(permissionCodes).stream()
                .map(permission -> permission.code())
                .collect(Collectors.toSet());
        for (PermissionCode permissionCode : permissionCodes) {
            if (!existingCodes.contains(permissionCode)) {
                throw new PermissionNotFoundException(permissionCode.value());
            }
        }
        return permissionCodes;
    }
}
