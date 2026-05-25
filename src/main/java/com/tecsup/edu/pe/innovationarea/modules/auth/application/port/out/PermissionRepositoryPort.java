package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;

import java.util.List;
import java.util.Set;

public interface PermissionRepositoryPort {

    List<Permission> findAllActive();

    Set<Permission> findAllActiveByCodes(Set<PermissionCode> codes);
}
