package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification.ApplicationStatusNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorFeedbackNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorAssignmentNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification.TeamInvitationNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification.ApplicationSubmittedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.event.MentorAssignmentRespondedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.SessionClosedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.event.TeamInvitationRespondedNotificationEvent;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.UUID;
import java.util.Set;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationEventListenersTest {

    @Test
    void routesExistingBusinessEventsToUserNotifications() {
        NotificationUseCase notifications = mock(NotificationUseCase.class);
        var listener = new NotificationEventListeners(notifications, mock(JdbcTemplate.class));
        UUID applicationId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        UUID invitationId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID applicantId = UUID.randomUUID();
        UUID invitedId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID teammateId = UUID.randomUUID();

        listener.applicationStatus(new ApplicationStatusNotificationEvent(applicationId, applicantId,
                "Propuesta", "ACCEPTED", "Bien"));
        listener.teamInvitation(new TeamInvitationNotificationEvent(teamId, "Equipo Alpha", invitationId, invitedId));
        listener.mentorFeedback(new MentorFeedbackNotificationEvent(projectId, Set.of(ownerId, teammateId), "Proyecto"));

        verify(notifications).create(eq(applicantId), eq(NotificationEventType.APPLICATION_STATUS),
                eq("Estado de postulación actualizado"), contains("Aceptada"), eq("APPLICATION"), eq(applicationId));
        verify(notifications).create(eq(invitedId), eq(NotificationEventType.TEAM_INVITATION),
                eq("Invitación a un equipo"), contains("Equipo Alpha"), eq("TEAM_INVITATION"), eq(invitationId));
        verify(notifications).create(eq(ownerId), eq(NotificationEventType.PROJECT_FEEDBACK),
                eq("Nuevo feedback del mentor"), contains("Proyecto"), eq("PROJECT"), eq(projectId));
        verify(notifications).create(eq(teammateId), eq(NotificationEventType.PROJECT_FEEDBACK),
                eq("Nuevo feedback del mentor"), contains("Proyecto"), eq("PROJECT"), eq(projectId));
    }

    @Test
    void invitedMentorReceivesOpenableAssignmentNotification() {
        NotificationUseCase notifications = mock(NotificationUseCase.class);
        UUID projectId = UUID.randomUUID();
        UUID mentorId = UUID.randomUUID();

        new NotificationEventListeners(notifications, mock(JdbcTemplate.class)).mentorAssigned(
                new MentorAssignmentNotificationEvent(projectId, mentorId, "Proyecto piloto"));

        verify(notifications).create(eq(mentorId), eq(NotificationEventType.MENTOR_ASSIGNED),
                eq("Invitación de mentoría"), contains("Proyecto piloto"), eq("MENTOR_ASSIGNMENT"), eq(projectId));
    }

    @Test
    void observedStatusUsesSpanishLabelAndPreservesReviewerComment() {
        NotificationUseCase notifications = mock(NotificationUseCase.class);
        UUID applicationId = UUID.randomUUID();
        UUID applicantId = UUID.randomUUID();

        new NotificationEventListeners(notifications, mock(JdbcTemplate.class)).applicationStatus(new ApplicationStatusNotificationEvent(
                applicationId, applicantId, "Propuesta", "OBSERVED", "Corrige el resumen"));

        verify(notifications).create(eq(applicantId), eq(NotificationEventType.APPLICATION_STATUS),
                eq("Estado de postulación actualizado"),
                eq("Tu postulación 'Propuesta' cambió a Observada. Observación: Corrige el resumen"),
                eq("APPLICATION"), eq(applicationId));
    }
    @Test
    void routesReviewQueueAndWorkflowResponsesToTheirRecipients() {
        var notifications = mock(NotificationUseCase.class);
        var jdbc = mock(JdbcTemplate.class);
        var listener = new NotificationEventListeners(notifications, jdbc);
        UUID reviewer = UUID.randomUUID();
        UUID actor = UUID.randomUUID();
        UUID application = UUID.randomUUID();
        UUID project = UUID.randomUUID();
        UUID team = UUID.randomUUID();
        UUID session = UUID.randomUUID();
        org.mockito.Mockito.doReturn(java.util.List.of(reviewer)).when(jdbc).query(
                contains("APPLICATION_REVIEW"), org.mockito.ArgumentMatchers.<RowMapper<UUID>>any(), eq(actor));

        listener.applicationSubmitted(new ApplicationSubmittedNotificationEvent(application, actor, "Riego", true));
        listener.mentorResponded(new MentorAssignmentRespondedNotificationEvent(project, reviewer, "Riego", false));
        listener.teamInvitationResponded(new TeamInvitationRespondedNotificationEvent(team, actor, "EcoRiego", true));
        listener.sessionClosed(new SessionClosedNotificationEvent(session, Set.of(actor), "Riego", true));
        listener.sessionClosed(new SessionClosedNotificationEvent(session, Set.of(actor), "Riego", false));
        listener.applicationStatus(new ApplicationStatusNotificationEvent(application, reviewer, "Riego",
                "OBSERVED", "Aclara la propuesta", true));

        verify(notifications).create(eq(reviewer), eq(NotificationEventType.APPLICATION_SUBMITTED),
                eq("Postulación reenviada"), contains("Riego"), eq("APPLICATION"), eq(application));
        verify(notifications).create(eq(reviewer), eq(NotificationEventType.MENTOR_ASSIGNMENT_RESPONDED),
                eq("Mentoría rechazada"), contains("Riego"), eq("PROJECT"), eq(project));
        verify(notifications).create(eq(actor), eq(NotificationEventType.TEAM_INVITATION_RESPONDED),
                eq("Invitación de equipo aceptada"), contains("EcoRiego"), eq("TEAM"), eq(team));
        verify(notifications).create(eq(actor), eq(NotificationEventType.SESSION_CANCELLED),
                eq("Sesión de asesoría cancelada"), contains("Riego"), eq("MENTOR_SESSION"), eq(session));
        verify(notifications).create(eq(actor), eq(NotificationEventType.SESSION_COMPLETED),
                eq("Sesión de asesoría finalizada"), contains("Riego"), eq("MENTOR_SESSION"), eq(session));
        verify(notifications).create(eq(reviewer), eq(NotificationEventType.REFERRAL_STATUS),
                eq("Estado del proyecto referido"), contains("Aclara la propuesta"), eq("APPLICATION"), eq(application));
    }
}
