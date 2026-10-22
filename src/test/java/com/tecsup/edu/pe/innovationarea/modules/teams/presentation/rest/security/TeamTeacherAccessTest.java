package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TeamTeacherAccessTest {

    @Test
    void teacherMustScopeSearchToOwnMembershipOrMentoredProject() {
        UUID teacherId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamProjectMentorLookupPort mentors = mock(TeamProjectMentorLookupPort.class);
        when(mentors.isActiveMentor(projectId, teacherId)).thenReturn(true);
        var access = new TeamTeacherAccess(teams, mentors);
        Authentication teacher = actor(teacherId, Set.of("TEACHER"), Set.of("TEAM_READ"));

        assertThat(access.canSearch(null, null, teacher)).isFalse();
        assertThat(access.canSearch(null, UUID.randomUUID(), teacher)).isFalse();
        assertThat(access.canSearch(null, teacherId, teacher)).isTrue();
        assertThat(access.canSearch(projectId, null, teacher)).isTrue();
        assertThat(access.canSearch(UUID.randomUUID(), null, teacher)).isFalse();
        assertThat(access.canSearch(null, null, actor(UUID.randomUUID(), Set.of("ADMIN"), Set.of("TEAM_READ"))))
                .isTrue();
    }

    @Test
    void teacherCanReadOnlyOwnOrMentoredLinkedTeam() {
        UUID teacherId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(ownerId), Instant.parse("2026-10-17T10:00:00Z"));
        team.linkProject(new ProjectId(projectId), new UserId(ownerId), Instant.parse("2026-10-17T11:00:00Z"));
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamProjectMentorLookupPort mentors = mock(TeamProjectMentorLookupPort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));
        var access = new TeamTeacherAccess(teams, mentors);
        Authentication teacher = actor(teacherId, Set.of("TEACHER"), Set.of("TEAM_READ"));

        assertThat(access.canViewTeam(team.id().value(), teacher)).isFalse();
        when(mentors.isActiveMentor(projectId, teacherId)).thenReturn(true);
        assertThat(access.canViewTeam(team.id().value(), teacher)).isTrue();
        assertThat(access.canViewTeam(UUID.randomUUID(), teacher)).isFalse();
        assertThat(access.canViewTeam(team.id().value(), actor(ownerId, Set.of("TEACHER"), Set.of("TEAM_READ"))))
                .isTrue();
    }

    private Authentication actor(UUID id, Set<String> roles, Set<String> permissions) {
        var principal = new AuthenticatedUser(id, "teacher@example.test", "session", roles, permissions);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }
}
