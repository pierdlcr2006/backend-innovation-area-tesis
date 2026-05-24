package com.tecsup.edu.pe.innovationarea.modules.users.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class RoleAssignmentNotAllowedException extends BusinessException {

    public RoleAssignmentNotAllowedException(String message) {
        super("USER_ROLE_ASSIGNMENT_NOT_ALLOWED", message);
    }
}
