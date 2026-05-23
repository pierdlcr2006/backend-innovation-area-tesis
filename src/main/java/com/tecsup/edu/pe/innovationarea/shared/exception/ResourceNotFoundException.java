package com.tecsup.edu.pe.innovationarea.shared.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String code, String message) {
        super(code, message);
    }
}
