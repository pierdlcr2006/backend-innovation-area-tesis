package com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

public class PermissionNotFoundException extends ResourceNotFoundException {

    public PermissionNotFoundException(String permissionCode) {
        super("PERMISSION_NOT_FOUND", "Permission not found: " + permissionCode);
    }
}
