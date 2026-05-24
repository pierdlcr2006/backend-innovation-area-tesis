package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidUserTypeException extends BusinessException {

    public InvalidUserTypeException(String message) {
        super("USER_INVALID_TYPE", message);
    }
}
