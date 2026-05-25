package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class TeamNotFoundException extends ResourceNotFoundException {

    public TeamNotFoundException(UUID id) {
        super("TEAM_NOT_FOUND", "Team was not found: " + id);
    }
}
