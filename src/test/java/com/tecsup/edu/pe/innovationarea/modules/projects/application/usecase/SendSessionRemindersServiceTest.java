package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SendSessionRemindersServiceTest {
    @Test
    void remindsMentorOwnerAndLinkedTeamWithoutDuplicateRecipient() {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID(), teammate = UUID.randomUUID();
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        var candidate = new SessionReminderCandidate(UUID.randomUUID(), project.id().value(), mentor,
                project.name(), now.plusSeconds(23 * 3600));
        SessionReminderQueryPort query = mock(SessionReminderQueryPort.class);
        ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
        ProjectFeedbackRecipientPort team = mock(ProjectFeedbackRecipientPort.class);
        SessionReminderDeliveryPort delivery = mock(SessionReminderDeliveryPort.class);
        when(query.dueBetween(now, now.plusSeconds(24 * 3600))).thenReturn(List.of(candidate));
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(team.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of(owner, teammate));

        new SendSessionRemindersService(query, projects, team, delivery,
                Clock.fixed(now, ZoneOffset.UTC)).sendDue();

        verify(delivery).sendOnce(mentor, candidate);
        verify(delivery).sendOnce(owner, candidate);
        verify(delivery).sendOnce(teammate, candidate);
        verify(delivery, times(3)).sendOnce(any(), eq(candidate));
    }
}
