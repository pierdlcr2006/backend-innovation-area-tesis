package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TeamRestMapperPrivacyTest {

    @Test
    void onlyManagersCanSeeOtherPeoplesInvitations() {
        UUID owner = UUID.randomUUID();
        UUID invited = UUID.randomUUID();
        UUID anotherInvited = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(owner), now);
        team.inviteMember(new UserId(invited), new UserId(owner), TeamRole.MEMBER, null,
                now.plusSeconds(3600), now);
        team.inviteMember(new UserId(anotherInvited), new UserId(owner), TeamRole.MEMBER, null,
                now.plusSeconds(3600), now);
        var result = TeamApplicationMapper.toResult(team);

        assertThat(TeamRestMapper.toResponse(result, owner).invitations()).hasSize(2);
        assertThat(TeamRestMapper.toResponse(result, invited).invitations())
                .extracting(invitation -> invitation.invitedUserId()).containsExactly(invited);
        assertThat(TeamRestMapper.toResponse(result, UUID.randomUUID()).invitations()).isEmpty();
        assertThat(TeamRestMapper.toResponse(result, invited).participations())
                .allMatch(participation -> invited.equals(participation.targetUserId()));
    }
}
