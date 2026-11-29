package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "Reglas y contexto necesarios para construir y validar el formulario de postulacion")
public record ApplicationRequirementsResponse(
        boolean eligible,
        List<String> blockingReasons,
        String originType,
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
        String innovationLineCode,
        List<ApplicationDocumentRequirementResponse> documentRequirements
) {
}
