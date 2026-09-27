package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationEventLookupPort {

    Optional<String> findOpenEditionEventType(UUID editionId);

    Optional<UUID> findActiveOpenCallIdForEdition(UUID editionId);

    List<UUID> findOpenChallengeIdsForEdition(UUID editionId);

    boolean existsOpenCallForEdition(UUID callId, UUID editionId);

    boolean existsOpenChallengeForEdition(UUID challengeId, UUID editionId);

    Optional<ApplicationRequirementsContext> findRequirementsContext(UUID editionId, UUID callId, UUID challengeId);

    Optional<Integer> findCallMaxTeamSize(UUID callId);
}
