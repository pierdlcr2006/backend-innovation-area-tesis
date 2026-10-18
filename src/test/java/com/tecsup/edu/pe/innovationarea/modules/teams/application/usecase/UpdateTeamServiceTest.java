package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.UpdateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateTeamServiceTest {

    @Test
    void rejectsStudentWithGlobalUpdatePermissionButNoTeamRole() {
        UUID ownerId = UUID.randomUUID();
        UUID strangerId = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Original", null, new CampusCode("LIMA"), Set.of(),
                new UserId(ownerId), Instant.parse("2026-10-17T10:00:00Z"));
        TeamRepositoryPort repository = mock(TeamRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        CampusLookupPort campuses = mock(CampusLookupPort.class);
        TeamAuditPort audit = mock(TeamAuditPort.class);
        TeamEventPublisherPort events = mock(TeamEventPublisherPort.class);
        when(users.existsActiveById(strangerId)).thenReturn(true);
        when(campuses.existsByCode("LIMA")).thenReturn(true);
        when(repository.findById(team.id().value())).thenReturn(Optional.of(team));
        var service = new UpdateTeamService(repository, users, campuses, audit, events,
                Clock.fixed(Instant.parse("2026-10-17T10:01:00Z"), ZoneOffset.UTC));

        assertThatThrownBy(() -> service.update(new UpdateTeamCommand(team.id().value(), "Hack", null,
                "LIMA", Set.of(), strangerId))).isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).save(any());
    }
}
