package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException(String message) {
        super("AUTH_INVALID_CREDENTIALS", message);
    }
}
