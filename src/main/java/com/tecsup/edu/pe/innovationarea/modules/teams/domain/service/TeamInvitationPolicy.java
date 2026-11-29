package com.tecsup.edu.pe.innovationarea.modules.teams.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamInvitationAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamMemberAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

import java.time.Instant;

public class TeamInvitationPolicy {

    public void ensureCanInvite(Team team, UserId userId, Instant now) {
        if (team.isActiveMember(userId)) {
            throw new TeamMemberAlreadyExistsException(userId.value());
        }
        if (team.hasPendingInvitationFor(userId, now)) {
            throw new TeamInvitationAlreadyExistsException(userId.value());
        }
    }
}
