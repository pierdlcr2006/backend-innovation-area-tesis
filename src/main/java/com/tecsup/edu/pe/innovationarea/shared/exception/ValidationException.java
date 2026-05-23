package com.tecsup.edu.pe.innovationarea.shared.exception;

public class ValidationException extends BusinessException {

    public ValidationException(String code, String message) {
        super(code, message);
    }
}
