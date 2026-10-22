package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("teamTeacherAccess")
public class TeamTeacherAccess {
    private final TeamRepositoryPort teams;
    private final TeamProjectMentorLookupPort mentors;

    public TeamTeacherAccess(TeamRepositoryPort teams, TeamProjectMentorLookupPort mentors) {
        this.teams = teams;
        this.mentors = mentors;
    }

    public boolean canSearch(UUID projectId, UUID memberId, Authentication authentication) {
        AuthenticatedUser actor = actor(authentication);
        if (actor == null) {
            return false;
        }
        if (!scopedTeacher(actor)) {
            return true;
        }
        if (memberId != null && memberId.equals(actor.id())) {
            return true;
        }
        return projectId != null && mentors.isActiveMentor(projectId, actor.id());
    }

    public boolean canViewTeam(UUID teamId, Authentication authentication) {
        AuthenticatedUser actor = actor(authentication);
        if (actor == null) {
            return false;
        }
        if (!scopedTeacher(actor)) {
            return true;
        }
        return teams.findById(teamId).filter(team -> !team.deleted())
                .map(team -> team.members().stream().anyMatch(member -> member.active()
                        && member.userId().value().equals(actor.id()) && member.role() != TeamRole.MENTOR)
                        || team.projects().stream().anyMatch(project -> project.active()
                        && mentors.isActiveMentor(project.projectId().value(), actor.id())))
                .orElse(false);
    }

    private boolean scopedTeacher(AuthenticatedUser actor) {
        return actor.roles().contains("TEACHER") && !actor.permissions().contains("PROJECT_APPROVE");
    }

    private AuthenticatedUser actor(Authentication authentication) {
        return authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user ? user : null;
    }
}
