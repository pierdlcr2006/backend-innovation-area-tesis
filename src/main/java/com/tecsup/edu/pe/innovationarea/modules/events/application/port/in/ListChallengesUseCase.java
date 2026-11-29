package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;

import java.util.List;
import java.util.UUID;

public interface ListChallengesUseCase {

    List<ChallengeResult> listByEdition(UUID editionId);
}
