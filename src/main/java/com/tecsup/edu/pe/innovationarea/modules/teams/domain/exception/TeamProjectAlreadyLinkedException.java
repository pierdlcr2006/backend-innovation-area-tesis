package com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class TeamProjectAlreadyLinkedException extends BusinessException {

    public TeamProjectAlreadyLinkedException(UUID projectId) {
        super("TEAM_PROJECT_ALREADY_LINKED", "Project is already linked to team: " + projectId);
    }
}
