package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.ChangeUserStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

public interface ChangeUserStatusUseCase {

    UserResult changeStatus(ChangeUserStatusCommand command);
}
