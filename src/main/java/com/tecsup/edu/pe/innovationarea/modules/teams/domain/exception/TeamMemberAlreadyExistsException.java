package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class TeamMemberAlreadyExistsException extends BusinessException {

    public TeamMemberAlreadyExistsException(UUID userId) {
        super("TEAM_MEMBER_ALREADY_EXISTS", "User is already an active team member: " + userId);
    }
}
