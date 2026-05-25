package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class TeamOwnershipViolationException extends BusinessException {

    public TeamOwnershipViolationException(String message) {
        super("TEAM_OWNERSHIP_VIOLATION", message);
    }
}
