package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationRequirementsResult;

import java.util.UUID;
import java.util.List;

public interface GetApplicationRequirementsUseCase {

    List<ChallengeOption> listOpenChallenges(UUID editionId);

    record ChallengeOption(UUID id, String title) {}

    ApplicationRequirementsResult get(UUID editionId, String originType, UUID callId, UUID challengeId, UUID actorId);
}
