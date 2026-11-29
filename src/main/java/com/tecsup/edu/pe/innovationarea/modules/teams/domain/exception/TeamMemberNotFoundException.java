package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class TeamMemberNotFoundException extends ResourceNotFoundException {

    public TeamMemberNotFoundException(UUID userId) {
        super("TEAM_MEMBER_NOT_FOUND", "Team member was not found: " + userId);
    }
}
