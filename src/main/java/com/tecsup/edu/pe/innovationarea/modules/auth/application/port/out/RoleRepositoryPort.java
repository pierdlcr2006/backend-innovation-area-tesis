package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;

import java.util.Optional;

public interface RoleRepositoryPort {

    Optional<Role> findByCode(RoleCode code);
}
