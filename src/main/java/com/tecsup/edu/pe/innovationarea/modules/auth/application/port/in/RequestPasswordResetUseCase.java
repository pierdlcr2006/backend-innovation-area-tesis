package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RequestPasswordResetCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MessageResult;

public interface RequestPasswordResetUseCase {

    MessageResult requestReset(RequestPasswordResetCommand command);
}
