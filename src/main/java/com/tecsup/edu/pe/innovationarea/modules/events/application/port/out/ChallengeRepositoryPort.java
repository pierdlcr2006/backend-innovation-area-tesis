package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChallengeRepositoryPort {

    Optional<Challenge> findById(UUID id);

    List<Challenge> findAllByEditionId(UUID editionId);

    Challenge save(Challenge challenge);
}
