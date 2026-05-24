package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException() {
        super("USER_NOT_FOUND", "User was not found");
    }
}
