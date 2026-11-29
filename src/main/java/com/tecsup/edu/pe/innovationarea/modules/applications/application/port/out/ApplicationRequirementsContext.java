package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.time.LocalDate;
import java.util.UUID;

public record ApplicationRequirementsContext(
        String eventType,
        String eventName,
        UUID editionId,
        String editionName,
        LocalDate editionStartDate,
        LocalDate editionEndDate,
        UUID callId,
        String callTitle,
        String callDescription,
        LocalDate callStartDate,
        LocalDate callEndDate,
        String callRules,
        String callRequirements,
        Integer maxTeamSize,
        UUID challengeId,
        String challengeTitle,
        String challengeProblem,
        String challengeExpectedOutcome,
        String challengeSponsor,
        String challengeInnovationLineCode
) {
}
