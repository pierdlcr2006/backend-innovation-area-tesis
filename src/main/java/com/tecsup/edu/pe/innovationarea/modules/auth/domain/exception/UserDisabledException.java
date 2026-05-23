package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class UserDisabledException extends BusinessException {

    public UserDisabledException(String message) {
        super("AUTH_USER_DISABLED", message);
    }
}
