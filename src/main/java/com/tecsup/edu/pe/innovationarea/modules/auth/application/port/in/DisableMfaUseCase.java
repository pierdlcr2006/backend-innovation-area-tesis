package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DisableMfaCommand;

public interface DisableMfaUseCase {

    void disable(DisableMfaCommand command);
}
