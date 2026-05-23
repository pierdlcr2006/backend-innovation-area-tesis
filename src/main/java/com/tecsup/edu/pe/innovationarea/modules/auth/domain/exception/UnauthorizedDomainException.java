package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class UnauthorizedDomainException extends BusinessException {

    public UnauthorizedDomainException(String message) {
        super("AUTH_UNAUTHORIZED_DOMAIN", message);
    }
}
