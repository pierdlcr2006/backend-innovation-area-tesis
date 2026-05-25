package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class RolePermissionUpdateNotAllowedException extends BusinessException {

    public RolePermissionUpdateNotAllowedException(String message) {
        super("ROLE_PERMISSION_UPDATE_NOT_ALLOWED", message);
    }
}
