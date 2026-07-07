package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import java.util.UUID;

public interface ChallengeApplicationLookupPort {

    boolean existsApplicationsByChallengeId(UUID challengeId);
}
