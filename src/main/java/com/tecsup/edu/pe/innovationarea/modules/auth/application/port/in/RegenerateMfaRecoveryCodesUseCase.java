package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RegenerateMfaRecoveryCodesCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaRecoveryCodesResult;

public interface RegenerateMfaRecoveryCodesUseCase {

    MfaRecoveryCodesResult regenerate(RegenerateMfaRecoveryCodesCommand command);
}
