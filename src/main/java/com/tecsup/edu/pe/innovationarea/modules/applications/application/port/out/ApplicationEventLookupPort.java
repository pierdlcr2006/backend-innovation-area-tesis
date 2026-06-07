package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationEventLookupPort {

    Optional<String> findOpenEditionEventType(UUID editionId);

    Optional<UUID> findActiveOpenCallIdForEdition(UUID editionId);

    Optional<UUID> findOpenChallengeIdForEdition(UUID editionId);

    boolean existsOpenCallForEdition(UUID callId, UUID editionId);

    boolean existsOpenChallengeForEdition(UUID challengeId, UUID editionId);
}
