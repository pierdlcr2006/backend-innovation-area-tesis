package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.UUID;

public interface ApplicationEventLookupPort {

    boolean existsEdition(UUID editionId);

    boolean existsOpenCall(UUID callId);

    boolean existsOpenChallenge(UUID challengeId);
}
