package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.SetupMfaCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaSetupResult;

public interface SetupMfaUseCase {

    MfaSetupResult setup(SetupMfaCommand command);
}
