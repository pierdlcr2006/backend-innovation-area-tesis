package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification.ApplicationStatusNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorFeedbackNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorAssignmentNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification.TeamInvitationNotificationEvent;
import org.junit.jupiter.api.Test;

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
        var listener = new NotificationEventListeners(notifications);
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

        new NotificationEventListeners(notifications).mentorAssigned(
                new MentorAssignmentNotificationEvent(projectId, mentorId, "Proyecto piloto"));

        verify(notifications).create(eq(mentorId), eq(NotificationEventType.MENTOR_ASSIGNED),
                eq("Invitación de mentoría"), contains("Proyecto piloto"), eq("MENTOR_ASSIGNMENT"), eq(projectId));
    }

    @Test
    void observedStatusUsesSpanishLabelAndPreservesReviewerComment() {
        NotificationUseCase notifications = mock(NotificationUseCase.class);
        UUID applicationId = UUID.randomUUID();
        UUID applicantId = UUID.randomUUID();

        new NotificationEventListeners(notifications).applicationStatus(new ApplicationStatusNotificationEvent(
                applicationId, applicantId, "Propuesta", "OBSERVED", "Corrige el resumen"));

        verify(notifications).create(eq(applicantId), eq(NotificationEventType.APPLICATION_STATUS),
                eq("Estado de postulación actualizado"),
                eq("Tu postulación 'Propuesta' cambió a Observada. Observación: Corrige el resumen"),
                eq("APPLICATION"), eq(applicationId));
    }
}
