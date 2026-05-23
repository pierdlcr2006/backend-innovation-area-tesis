package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class TokenExpiredException extends BusinessException {

    public TokenExpiredException(String message) {
        super("AUTH_TOKEN_EXPIRED", message);
    }
}
