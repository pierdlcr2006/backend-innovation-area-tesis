package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LoginCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;

public interface LoginUseCase {

    AuthResult login(LoginCommand command);
}
