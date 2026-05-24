package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.CreateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

public interface CreateUserUseCase {

    UserResult create(CreateUserCommand command);
}
