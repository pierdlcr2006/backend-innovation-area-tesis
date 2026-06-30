package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaSetupCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaRecoveryCodesResult;

public interface VerifyMfaSetupUseCase {

    MfaRecoveryCodesResult verify(VerifyMfaSetupCommand command);
}
