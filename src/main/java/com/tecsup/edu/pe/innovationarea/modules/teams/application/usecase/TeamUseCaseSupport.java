package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.ProjectLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamStatus;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

final class TeamUseCaseSupport {

    private TeamUseCaseSupport() {
    }

    static void ensureUserExists(UUID userId, UserLookupPort userLookup) {
        if (userId == null || !userLookup.existsActiveById(userId)) {
            throw new BusinessException("TEAM_USER_NOT_FOUND", "Referenced user does not exist or is not active");
        }
    }

    static void ensureProjectExists(UUID projectId, ProjectLookupPort projectLookup) {
        if (projectId == null || !projectLookup.existsActiveById(projectId)) {
            throw new BusinessException("TEAM_PROJECT_NOT_FOUND", "Referenced project does not exist or is not active");
        }
    }

    static void ensureCampusExists(String campusCode, CampusLookupPort campusLookup) {
        if (campusCode != null && !campusCode.isBlank() && !campusLookup.existsByCode(campusCode)) {
            throw new BusinessException("TEAM_INVALID_CAMPUS", "Campus code is not valid");
        }
    }

    static void ensureManager(Team team, UUID actorId) {
        var userId = new UserId(actorId);
        if (!team.hasActiveMember(userId, TeamRole.OWNER)
                && !team.hasActiveMember(userId, TeamRole.CO_OWNER)) {
            throw new AccessDeniedException("Solo un propietario o copropietario puede gestionar el equipo");
        }
    }

    static void ensureOwner(Team team, UUID actorId) {
        if (!team.hasActiveMember(new UserId(actorId), TeamRole.OWNER)) {
            throw new AccessDeniedException("Solo un propietario puede realizar esta accion");
        }
    }

    static TeamRole parseRole(String value, TeamRole defaultValue) {
        return parseEnum(value, TeamRole.class, defaultValue);
    }

    static TeamStatus parseStatus(String value) {
        return parseEnum(value, TeamStatus.class, null);
    }

    static <T extends Enum<T>> T parseEnum(String value, Class<T> type, T defaultValue) {
        if (value == null || value.isBlank()) {
            if (defaultValue != null) {
                return defaultValue;
            }
            throw new BusinessException("TEAM_INVALID_ENUM_VALUE", "Required enum value is missing");
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("TEAM_INVALID_ENUM_VALUE", "Invalid " + type.getSimpleName() + " value: " + value);
        }
    }
}
