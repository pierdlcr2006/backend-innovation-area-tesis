package com.tecsup.edu.pe.innovationarea.modules.teams.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.InvalidTeamRoleAssignmentException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;

public class TeamMembershipPolicy {

    public void ensureAssignableRole(TeamRole role) {
        if (role == null) {
            throw new InvalidTeamRoleAssignmentException("Team role is required");
        }
    }
}
