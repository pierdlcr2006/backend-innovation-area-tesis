package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LogoutCommand;

public interface LogoutUseCase {

    void logout(LogoutCommand command);
}
