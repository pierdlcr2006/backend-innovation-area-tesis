package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DeleteRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;

public interface DeleteRoleUseCase {
    RoleResult delete(DeleteRoleCommand command);
}
