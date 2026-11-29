package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class UserAlreadyExistsException extends BusinessException {

    public UserAlreadyExistsException(String email) {
        super("USER_ALREADY_EXISTS", "User already exists with email: " + email);
    }
}
