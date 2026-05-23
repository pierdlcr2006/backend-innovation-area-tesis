package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;

import java.util.List;

public interface PermissionRepositoryPort {

    List<Permission> findAllActive();
}
