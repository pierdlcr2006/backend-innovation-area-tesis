package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Objects;

public final class ChallengeUpdatePolicy {

    private ChallengeUpdatePolicy() {
    }

    public static void validateUpdate(Challenge current, Challenge updated, EventEdition edition,
                                      boolean hasApplications) {
        validateEditableStatus(current.status());
        if (current.status() == ChallengeStatus.OPEN) {
            validateOpenUpdate(current, updated, edition, hasApplications);
        }
    }

    private static void validateEditableStatus(ChallengeStatus status) {
        if (status == ChallengeStatus.CLOSED || status == ChallengeStatus.ARCHIVED) {
            throw new BusinessException("EVENT_CHALLENGE_NOT_EDITABLE", "Closed or archived challenges cannot be edited");
        }
    }

    private static void validateOpenUpdate(Challenge current, Challenge updated, EventEdition edition,
                                           boolean hasApplications) {
        if (edition.status() != EventEditionStatus.OPEN) {
            throw new BusinessException("EVENT_CHALLENGE_OPEN_NOT_ALLOWED", "An open challenge can only be edited when its event edition is OPEN");
        }
        if (hasApplications && hasStructuralChanges(current, updated)) {
            throw new BusinessException("EVENT_CHALLENGE_SCOPE_LOCKED",
                    "Challenge title, problem statement and innovation line cannot be changed when it already has applications");
        }
    }

    private static boolean hasStructuralChanges(Challenge current, Challenge updated) {
        return !Objects.equals(current.title(), updated.title())
                || !Objects.equals(current.problemStatement(), updated.problemStatement())
                || !Objects.equals(current.innovationLineCode(), updated.innovationLineCode());
    }
}
