package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

public interface UpdateUserUseCase {

    UserResult update(UpdateUserCommand command);
}
