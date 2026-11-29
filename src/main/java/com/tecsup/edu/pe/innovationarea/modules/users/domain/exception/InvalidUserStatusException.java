package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidUserStatusException extends BusinessException {

    public InvalidUserStatusException(String message) {
        super("USER_INVALID_STATUS", message);
    }
}
