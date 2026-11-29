package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public final class ChallengeLifecyclePolicy {

    private ChallengeLifecyclePolicy() {
    }

    public static void validateCreation(Challenge challenge, EventEdition edition) {
        validateOpenRules(challenge.status(), edition);
    }

    public static void validateTransition(Challenge challenge, EventEdition edition, ChallengeStatus next) {
        if (!isAllowed(challenge.status(), next)) {
            throw new BusinessException("EVENT_INVALID_STATUS_TRANSITION", "Challenge cannot move from " + challenge.status() + " to " + next);
        }
        validateOpenRules(next, edition);
    }

    private static boolean isAllowed(ChallengeStatus current, ChallengeStatus next) {
        return switch (current) {
            case DRAFT -> next == ChallengeStatus.OPEN;
            case OPEN -> next == ChallengeStatus.CLOSED;
            case CLOSED -> next == ChallengeStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
    }

    private static void validateOpenRules(ChallengeStatus status, EventEdition edition) {
        if (status == ChallengeStatus.OPEN && edition.status() != EventEditionStatus.OPEN) {
            throw new BusinessException("EVENT_CHALLENGE_OPEN_NOT_ALLOWED", "A challenge can only be opened when its event edition is OPEN");
        }
    }
}
