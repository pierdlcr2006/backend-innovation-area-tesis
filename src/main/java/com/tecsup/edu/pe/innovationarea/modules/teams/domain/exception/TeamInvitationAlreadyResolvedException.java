package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class TeamInvitationAlreadyResolvedException extends BusinessException {

    public TeamInvitationAlreadyResolvedException() {
        super("TEAM_INVITATION_ALREADY_RESOLVED", "Team invitation is not pending");
    }
}
