package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.io.InputStream;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

final class ApplicationUseCaseSupport {

    private ApplicationUseCaseSupport() {
    }

    static void ensureUserExists(UUID userId, ApplicationUserLookupPort userLookup) {
        if (userId == null || !userLookup.existsActiveById(userId)) {
            throw new BusinessException("APPLICATION_USER_NOT_FOUND", "Application user does not exist or is inactive");
        }
    }

    static void ensureTeacher(UUID userId, ApplicationUserLookupPort userLookup) {
        if (userId == null || !userLookup.existsActiveTeacherById(userId)) {
            throw new BusinessException("APPLICATION_TEACHER_REQUIRED", "Teacher referral requires an active teacher user");
        }
    }

    static ApplicationEventScope resolveEventScope(ApplicationOriginType originType, UUID eventEditionId, UUID callId,
                                                   UUID challengeId, ApplicationEventLookupPort eventLookup) {
        if (eventEditionId == null) {
            throw new BusinessException("APPLICATION_EVENT_EDITION_REQUIRED", "Application must belong to an event edition");
        }
        String eventType = eventLookup.findOpenEditionEventType(eventEditionId).orElseThrow(() ->
                new BusinessException("APPLICATION_EVENT_EDITION_NOT_FOUND", "Event edition does not exist or is not open"));
        if (originType == ApplicationOriginType.OPEN_CALL) {
            if (!"PITCH_COMPETITION".equals(eventType)) {
                throw new BusinessException("APPLICATION_EVENT_TYPE_NOT_ALLOWED", "Open call applications are only allowed for Pitch Competition");
            }
            if (challengeId != null) {
                throw new BusinessException("APPLICATION_CHALLENGE_NOT_ALLOWED", "Pitch Competition applications cannot include a challenge");
            }
            UUID resolvedCallId = callId == null
                    ? eventLookup.findActiveOpenCallIdForEdition(eventEditionId).orElseThrow(() ->
                    new BusinessException("APPLICATION_CALL_NOT_OPEN", "No open call is active for this Pitch Competition edition"))
                    : callId;
            if (!eventLookup.existsOpenCallForEdition(resolvedCallId, eventEditionId)) {
                throw new BusinessException("APPLICATION_CALL_NOT_OPEN", "Call for applications does not exist, is not open or does not belong to the event edition");
            }
            return new ApplicationEventScope(resolvedCallId, null);
        }
        if (originType == ApplicationOriginType.TEACHER_REFERRAL) {
            if (!"PITCH_COMPETITION".equals(eventType)) {
                throw new BusinessException("APPLICATION_EVENT_TYPE_NOT_ALLOWED", "Teacher referrals are only allowed for Pitch Competition");
            }
            if (callId != null || challengeId != null) {
                throw new BusinessException("APPLICATION_SCOPE_NOT_ALLOWED", "Teacher referrals cannot include call or challenge ids");
            }
            return new ApplicationEventScope(null, null);
        }
        if (!"INNOVATION_CHALLENGE".equals(eventType)) {
            throw new BusinessException("APPLICATION_EVENT_TYPE_NOT_ALLOWED", "Challenge applications are only allowed for Innovation Challenge");
        }
        if (callId != null) {
            throw new BusinessException("APPLICATION_CALL_NOT_ALLOWED", "Innovation Challenge applications cannot include a call");
        }
        UUID resolvedChallengeId = challengeId == null
                ? resolveOpenChallengeId(eventEditionId, eventLookup)
                : challengeId;
        if (!eventLookup.existsOpenChallengeForEdition(resolvedChallengeId, eventEditionId)) {
            throw new BusinessException("APPLICATION_CHALLENGE_NOT_OPEN", "Challenge does not exist, is not open or does not belong to the event edition");
        }
        return new ApplicationEventScope(null, resolvedChallengeId);
    }

    private static UUID resolveOpenChallengeId(UUID eventEditionId, ApplicationEventLookupPort eventLookup) {
        List<UUID> openChallengeIds = eventLookup.findOpenChallengeIdsForEdition(eventEditionId);
        if (openChallengeIds.isEmpty()) {
            throw new BusinessException("APPLICATION_CHALLENGE_NOT_OPEN",
                    "No open challenge is active for this Innovation Challenge edition");
        }
        if (openChallengeIds.size() > 1) {
            throw new BusinessException("APPLICATION_CHALLENGE_REQUIRED",
                    "Challenge id is required when the Innovation Challenge edition has multiple open challenges");
        }
        return openChallengeIds.getFirst();
    }

    record ApplicationEventScope(UUID callId, UUID challengeId) {
    }

    static void ensureDocumentPresent(InputStream content, long size) {
        if (content == null || size <= 0) {
            throw new BusinessException("APPLICATION_EMPTY_DOCUMENT", "Application proposal document file is required");
        }
    }

    static List<ApplicationMember> toMembers(UUID applicantUserId, List<ApplicationMemberCommand> members, Instant now,
                                             ApplicationUserLookupPort userLookup) {
        return toMembers(applicantUserId, members, List.of(), now, userLookup);
    }

    /**
     * Reconstruye la lista de integrantes para guardar. Para un userId que ya
     * estaba en {@code existingMembers}, conserva su {@code id}/{@code createdAt}
     * en vez de generar uno nuevo: si se genera un id nuevo para un integrante
     * que ya existe (misma fila logica de application_members), la capa de
     * persistencia lo trata como una fila distinta e intenta insertarla antes de
     * eliminar la anterior (orphan removal), violando la restriccion unica
     * (application_id, user_id). Solo los userIds realmente nuevos reciben un id nuevo.
     */
    static List<ApplicationMember> toMembers(UUID applicantUserId, List<ApplicationMemberCommand> members,
                                             List<ApplicationMember> existingMembers, Instant now,
                                             ApplicationUserLookupPort userLookup) {
        var userIds = new LinkedHashSet<UUID>();
        userIds.add(applicantUserId);
        if (members != null) {
            members.forEach(member -> {
                if (member.userId() == null) {
                    throw new BusinessException("APPLICATION_MEMBER_USER_REQUIRED", "Application member user id is required");
                }
                userIds.add(member.userId());
            });
        }
        var existingByUserId = existingMembers.stream()
                .collect(java.util.stream.Collectors.toMap(ApplicationMember::userId, member -> member, (first, duplicate) -> first));
        return userIds.stream()
                .map(userId -> {
                    ensureUserExists(userId, userLookup);
                    ApplicationMember existing = existingByUserId.get(userId);
                    return existing != null ? existing : ApplicationMember.create(userId, now);
                })
                .toList();
    }

    static void ensureTeamSize(int memberCount, Integer maxTeamSize) {
        if (maxTeamSize != null && memberCount > maxTeamSize) {
            throw new BusinessException("APPLICATION_TEAM_SIZE_EXCEEDED",
                    "El equipo supera el maximo de " + maxTeamSize + " integrantes permitido por la convocatoria");
        }
    }

    static ApplicationOriginType parseOriginType(String value) {
        try {
            return ApplicationOriginType.valueOf(requiredEnum(value, "Application origin type is required"));
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_ORIGIN_TYPE", "Application origin type is not valid");
        }
    }

    static ApplicationStatus parseDecision(String value) {
        try {
            ApplicationStatus status = ApplicationStatus.valueOf(requiredEnum(value, "Application decision is required"));
            if (status != ApplicationStatus.UNDER_REVIEW && status != ApplicationStatus.OBSERVED
                    && status != ApplicationStatus.PRE_SELECTED
                    && status != ApplicationStatus.ACCEPTED && status != ApplicationStatus.REJECTED) {
                throw new IllegalArgumentException();
            }
            return status;
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_REVIEW_DECISION",
                    "La decision debe ser UNDER_REVIEW, OBSERVED, PRE_SELECTED, ACCEPTED o REJECTED");
        }
    }

    static ApplicationDocumentType parseDocumentType(String value) {
        if (value == null || value.isBlank()) {
            return ApplicationDocumentType.PROPOSAL;
        }
        try {
            return ApplicationDocumentType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_DOCUMENT_TYPE", "Application document type is not valid");
        }
    }

    private static String requiredEnum(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("APPLICATION_VALIDATION_ERROR", message);
        }
        return value.trim().toUpperCase();
    }
}
