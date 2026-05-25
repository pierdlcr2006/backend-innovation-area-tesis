package com.tecsup.edu.pe.innovationarea.modules.teams.domain.service;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class TeamParticipationPolicy {

    public void ensureValidDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new BusinessException("TEAM_INVALID_PARTICIPATION", "Participation description is required");
        }
    }
}
