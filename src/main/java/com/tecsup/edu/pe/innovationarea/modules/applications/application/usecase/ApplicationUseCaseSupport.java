package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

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

    static void ensureEventScope(ApplicationOriginType originType, UUID eventEditionId, UUID callId, UUID challengeId,
                                 ApplicationEventLookupPort eventLookup) {
        if (eventEditionId != null && !eventLookup.existsEdition(eventEditionId)) {
            throw new BusinessException("APPLICATION_EVENT_EDITION_NOT_FOUND", "Event edition does not exist");
        }
        if (originType == ApplicationOriginType.OPEN_CALL && !eventLookup.existsOpenCall(callId)) {
            throw new BusinessException("APPLICATION_CALL_NOT_OPEN", "Call for applications does not exist or is not open");
        }
        if (originType == ApplicationOriginType.CHALLENGE && !eventLookup.existsOpenChallenge(challengeId)) {
            throw new BusinessException("APPLICATION_CHALLENGE_NOT_OPEN", "Challenge does not exist or is not open");
        }
    }

    static List<ApplicationMember> toMembers(UUID applicantUserId, List<ApplicationMemberCommand> members, Instant now,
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
        return userIds.stream()
                .map(userId -> toMember(userId, now, userLookup))
                .toList();
    }

    static ApplicationMember toMember(UUID userId, Instant now, ApplicationUserLookupPort userLookup) {
        ensureUserExists(userId, userLookup);
        return ApplicationMember.create(userId, now);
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
            if (status != ApplicationStatus.UNDER_REVIEW && status != ApplicationStatus.PRE_SELECTED
                    && status != ApplicationStatus.ACCEPTED && status != ApplicationStatus.REJECTED) {
                throw new IllegalArgumentException();
            }
            return status;
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_REVIEW_DECISION",
                    "Application decision must be UNDER_REVIEW, PRE_SELECTED, ACCEPTED or REJECTED");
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
