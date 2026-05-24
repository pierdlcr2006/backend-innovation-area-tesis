package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.AssignRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

public interface AssignRoleToUserUseCase {

    UserResult assignRole(AssignRoleCommand command);
}
