package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

class TeamMemberHistoryTest {

    @Test
    void recordsAffectedMemberSeparatelyFromActor() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UserId owner = new UserId(UUID.randomUUID());
        UserId student = new UserId(UUID.randomUUID());
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(), owner, now);

        var invitation = team.inviteMember(student, owner, TeamRole.MEMBER, "Unete", now.plusSeconds(3600), now);
        team.acceptInvitation(invitation.id(), student, now.plusSeconds(10));
        team.changeMemberRole(student, TeamRole.CO_OWNER, owner, now.plusSeconds(20));
        team.removeMember(student, owner, now.plusSeconds(30));

        assertThat(team.participations().stream()
                .filter(participation -> participation.targetUserId() != null)
                .toList()).extracting(TeamParticipation::targetUserId)
                .containsExactly(student, student, student, student);
        assertThat(team.participations().stream()
                .filter(participation -> participation.type() == TeamParticipationType.MEMBER_REMOVED)
                .findFirst().orElseThrow().actorId()).isEqualTo(owner);
    }

    @Test
    void keepsAtLeastOneOwnerInActiveTeam() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UserId owner = new UserId(UUID.randomUUID());
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(), owner, now);

        assertThatThrownBy(() -> team.removeMember(owner, owner, now.plusSeconds(1)))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> team.changeMemberRole(owner, TeamRole.MEMBER, owner, now.plusSeconds(1)))
                .isInstanceOf(BusinessException.class);
        assertThat(team.activeOwnersCount()).isEqualTo(1);
    }

    @Test
    void recordsRejectionAgainstInvitedStudent() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UserId owner = new UserId(UUID.randomUUID());
        UserId student = new UserId(UUID.randomUUID());
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(), owner, now);
        var invitation = team.inviteMember(student, owner, TeamRole.MEMBER, null, now.plusSeconds(3600), now);

        team.rejectInvitation(invitation.id(), student, now.plusSeconds(10));

        assertThat(team.participations()).filteredOn(participation ->
                participation.type() == TeamParticipationType.INVITATION_REJECTED)
                .singleElement().satisfies(participation ->
                        assertThat(participation.targetUserId()).isEqualTo(student));
        assertThat(team.isActiveMember(student)).isFalse();
    }
}
