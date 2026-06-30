package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaStatusResult;

import java.util.UUID;

public interface GetMfaStatusUseCase {

    MfaStatusResult getStatus(UUID actorId);
}
