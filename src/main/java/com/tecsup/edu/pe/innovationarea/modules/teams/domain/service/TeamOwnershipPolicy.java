package com.tecsup.edu.pe.innovationarea.modules.teams.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamOwnershipViolationException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

public class TeamOwnershipPolicy {

    public void ensureCanRemoveMember(Team team, UserId userId) {
        if (team.hasActiveMember(userId, TeamRole.OWNER) && team.activeOwnersCount() <= 1) {
            throw new TeamOwnershipViolationException("The last active owner cannot be removed");
        }
    }

    public void ensureCanChangeRole(Team team, UserId userId, TeamRole nextRole) {
        if (team.hasActiveMember(userId, TeamRole.OWNER) && nextRole != TeamRole.OWNER && team.activeOwnersCount() <= 1) {
            throw new TeamOwnershipViolationException("The last active owner must keep OWNER role");
        }
    }

    public void ensureCanLeave(Team team, UserId userId) {
        ensureCanRemoveMember(team, userId);
    }
}
