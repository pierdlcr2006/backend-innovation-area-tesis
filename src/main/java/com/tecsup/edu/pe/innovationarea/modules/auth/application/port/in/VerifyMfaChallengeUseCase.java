package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;

public interface VerifyMfaChallengeUseCase {

    AuthResult verify(VerifyMfaChallengeCommand command);
}
