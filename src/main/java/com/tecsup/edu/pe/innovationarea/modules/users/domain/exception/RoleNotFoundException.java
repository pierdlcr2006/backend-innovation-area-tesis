package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

public class RoleNotFoundException extends ResourceNotFoundException {

    public RoleNotFoundException(String roleCode) {
        super("ROLE_NOT_FOUND", "Role was not found: " + roleCode);
    }
}
