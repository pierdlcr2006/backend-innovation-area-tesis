package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

final class ProjectUseCaseSupport {

    private ProjectUseCaseSupport() {
    }

    static void ensureUserExists(UUID userId, UserLookupPort userLookup) {
        if (userId == null || !userLookup.existsActiveById(userId)) {
            throw new BusinessException("PROJECT_USER_NOT_FOUND", "Referenced user does not exist or is not active");
        }
    }

    static void ensureCampusExists(String campusCode, CampusLookupPort campusLookup) {
        if (campusCode != null && !campusCode.isBlank() && !campusLookup.existsByCode(campusCode)) {
            throw new BusinessException("PROJECT_INVALID_CAMPUS", "Campus code is not valid");
        }
    }

    static ProjectVisibility parseVisibility(String value) {
        return parseEnum(value, ProjectVisibility.class, ProjectVisibility.INTERNAL);
    }

    static ProjectStatus parseStatus(String value) {
        return parseEnum(value, ProjectStatus.class, null);
    }

    static ProjectMemberRole parseMemberRole(String value) {
        return parseEnum(value, ProjectMemberRole.class, ProjectMemberRole.MEMBER);
    }

    static ProjectDocumentType parseDocumentType(String value) {
        return parseEnum(value, ProjectDocumentType.class, ProjectDocumentType.DOCUMENT);
    }

    static <T extends Enum<T>> T parseEnum(String value, Class<T> type, T defaultValue) {
        if (value == null || value.isBlank()) {
            if (defaultValue != null) {
                return defaultValue;
            }
            throw new BusinessException("PROJECT_INVALID_ENUM_VALUE", "Required enum value is missing");
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("PROJECT_INVALID_ENUM_VALUE", "Invalid " + type.getSimpleName() + " value: " + value);
        }
    }
}
