package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class TeamProjectNotLinkedException extends ResourceNotFoundException {

    public TeamProjectNotLinkedException(UUID projectId) {
        super("TEAM_PROJECT_NOT_LINKED", "Project is not linked to team: " + projectId);
    }
}
