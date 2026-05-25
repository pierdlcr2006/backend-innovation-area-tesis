package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class TeamInvitationAlreadyExistsException extends BusinessException {

    public TeamInvitationAlreadyExistsException(UUID userId) {
        super("TEAM_INVITATION_ALREADY_EXISTS", "There is already a pending invitation for user: " + userId);
    }
}
