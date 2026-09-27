package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationRequirementsResult;

import java.util.UUID;

public interface GetApplicationRequirementsUseCase {

    ApplicationRequirementsResult get(UUID editionId, String originType, UUID callId, UUID challengeId, UUID actorId);
}
