package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class RoleAlreadyExistsException extends BusinessException {

    public RoleAlreadyExistsException(String roleCode) {
        super("ROLE_ALREADY_EXISTS", "Role already exists: " + roleCode);
    }
}
