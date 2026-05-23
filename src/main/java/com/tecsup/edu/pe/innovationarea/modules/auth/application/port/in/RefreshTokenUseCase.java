package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RefreshTokenCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;

public interface RefreshTokenUseCase {

    AuthResult refresh(RefreshTokenCommand command);
}
