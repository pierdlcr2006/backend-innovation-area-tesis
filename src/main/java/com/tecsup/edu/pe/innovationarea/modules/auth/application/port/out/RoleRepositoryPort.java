package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RoleRepositoryPort {

    Optional<Role> findByCode(RoleCode code);

    List<Role> findAllActive();

    Role replacePermissions(RoleCode roleCode, Set<PermissionCode> permissionCodes);
}
