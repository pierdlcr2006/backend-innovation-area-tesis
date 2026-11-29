package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface RoleRepositoryPort {

    Optional<Role> findByCode(RoleCode code);

    List<Role> findAllActive();

    boolean existsByCode(RoleCode code);

    boolean hasActiveUsersDependingOnlyOnRole(RoleCode roleCode);

    Set<UUID> findActiveUserIdsByRole(RoleCode roleCode);

    Role save(Role role, Set<PermissionCode> permissionCodes);

    Role updateDetails(RoleCode roleCode, String name, String description);

    Role changeStatus(RoleCode roleCode, boolean active);

    Role replacePermissions(RoleCode roleCode, Set<PermissionCode> permissionCodes);
}
