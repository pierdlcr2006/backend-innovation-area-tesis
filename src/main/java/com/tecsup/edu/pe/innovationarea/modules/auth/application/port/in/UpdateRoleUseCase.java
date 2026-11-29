package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;

public interface UpdateRoleUseCase {
    RoleResult update(UpdateRoleCommand command);
}
