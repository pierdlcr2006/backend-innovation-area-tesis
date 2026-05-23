package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import java.util.UUID;

public interface ValidatePermissionUseCase {

    boolean hasPermission(UUID userId, String permission);
}
