package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.CreateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;

public interface CreateRoleUseCase {
    RoleResult create(CreateRoleCommand command);
}
