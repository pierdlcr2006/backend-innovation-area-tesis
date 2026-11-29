package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRolePermissionsCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;

public interface UpdateRolePermissionsUseCase {
    RoleResult updatePermissions(UpdateRolePermissionsCommand command);
}
