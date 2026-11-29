package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaChallenge;

import java.util.Optional;
import java.util.UUID;

public interface MfaChallengeRepositoryPort {

    Optional<MfaChallenge> findById(UUID id);

    MfaChallenge save(MfaChallenge challenge);
}
