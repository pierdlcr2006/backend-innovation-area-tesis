package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class TeamInvitationNotFoundException extends ResourceNotFoundException {

    public TeamInvitationNotFoundException(UUID invitationId) {
        super("TEAM_INVITATION_NOT_FOUND", "Team invitation was not found: " + invitationId);
    }
}
