package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectCommentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorFeedbackNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddMentorFeedbackServiceTest {

    @Test
    void notifiesActiveProjectAndLinkedTeamMembersOnceButNotMentor() {
        UUID owner = UUID.randomUUID();
        UUID mentor = UUID.randomUUID();
        UUID student = UUID.randomUUID();
        UUID linkedTeammate = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        project.addMember(new UserId(student), ProjectMemberRole.MEMBER, new UserId(owner), now);

        ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        ProjectFeedbackRecipientPort recipients = mock(ProjectFeedbackRecipientPort.class);
        MentorFeedbackNotificationPort notifications = mock(MentorFeedbackNotificationPort.class);
        when(users.existsActiveById(mentor)).thenReturn(true);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(recipients.activeLinkedTeamMemberIds(project.id().value()))
                .thenReturn(Set.of(student, linkedTeammate, mentor));

        var service = new AddMentorFeedbackService(projects, users, mock(ProjectAuditPort.class),
                mock(ProjectEventPublisherPort.class), notifications, recipients, Clock.fixed(now, ZoneOffset.UTC));
        service.add(new AddProjectCommentCommand(project.id().value(), "Revisar prototipo", mentor));

        verify(notifications).notifyParticipants(project.id().value(), Set.of(owner, student, linkedTeammate),
                "Proyecto");
    }
}
