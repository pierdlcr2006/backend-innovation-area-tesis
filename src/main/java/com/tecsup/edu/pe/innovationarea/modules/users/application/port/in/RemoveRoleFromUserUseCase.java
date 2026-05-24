package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.RemoveRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

public interface RemoveRoleFromUserUseCase {

    UserResult removeRole(RemoveRoleCommand command);
}
