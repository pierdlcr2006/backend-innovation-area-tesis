package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class RoleUpdateNotAllowedException extends BusinessException {

    public RoleUpdateNotAllowedException(String message) {
        super("ROLE_UPDATE_NOT_ALLOWED", message);
    }
}
