package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InvalidTeamRoleAssignmentException extends BusinessException {

    public InvalidTeamRoleAssignmentException(String message) {
        super("TEAM_INVALID_ROLE_ASSIGNMENT", message);
    }
}
