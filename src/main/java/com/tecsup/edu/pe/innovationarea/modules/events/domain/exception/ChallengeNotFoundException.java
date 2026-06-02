package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class ChallengeNotFoundException extends BusinessException {

    public ChallengeNotFoundException(UUID challengeId) {
        super("EVENT_CHALLENGE_NOT_FOUND", "Challenge was not found: " + challengeId);
    }
}
