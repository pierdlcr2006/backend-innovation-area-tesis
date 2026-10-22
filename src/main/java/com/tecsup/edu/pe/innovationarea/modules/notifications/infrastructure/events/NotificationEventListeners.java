package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification.ApplicationStatusNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorFeedbackNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.MentorAssignmentNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.SessionScheduledNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.DeliverableSubmittedEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.DeliverableEvaluatedEvent;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification.TeamInvitationNotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListeners {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationEventListeners.class);

    private final NotificationUseCase notifications;

    public NotificationEventListeners(NotificationUseCase notifications) {
        this.notifications = notifications;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void applicationStatus(ApplicationStatusNotificationEvent event) {
        safely(() -> notifications.create(event.recipientUserId(), NotificationEventType.APPLICATION_STATUS,
                "Estado de postulación actualizado", "Tu postulación '" + event.title() + "' cambió a "
                        + ApplicationStatus.valueOf(event.status()).label()
                        + (event.comments() == null ? "" : ". Observación: " + event.comments()),
                "APPLICATION", event.applicationId()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void teamInvitation(TeamInvitationNotificationEvent event) {
        safely(() -> notifications.create(event.invitedUserId(), NotificationEventType.TEAM_INVITATION,
                "Invitación a un equipo", "Recibiste una invitación para unirte al equipo '" + event.teamName() + "'.",
                "TEAM_INVITATION", event.invitationId()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void mentorFeedback(MentorFeedbackNotificationEvent event) {
        event.recipientIds().forEach(recipientId -> safely(() -> notifications.create(recipientId,
                NotificationEventType.PROJECT_FEEDBACK, "Nuevo feedback del mentor",
                "El mentor dejó feedback en tu proyecto '" + event.projectName() + "'.",
                "PROJECT", event.projectId())));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void mentorAssigned(MentorAssignmentNotificationEvent event) {
        safely(() -> notifications.create(event.mentorUserId(), NotificationEventType.MENTOR_ASSIGNED,
                "Invitación de mentoría", "Te invitaron a ser mentor del proyecto '" + event.projectName()
                        + "'. Acepta o rechaza la invitación desde tus asignaciones.",
                "MENTOR_ASSIGNMENT", event.projectId()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sessionScheduled(SessionScheduledNotificationEvent event) {
        String title = event.rescheduled() ? "Sesión de asesoría reprogramada" : "Nueva sesión de asesoría";
        String body = "La sesión del proyecto '" + event.projectName() + "' "
                + (event.rescheduled() ? "se reprogramó" : "se programó") + " para " + event.startsAt() + " (UTC).";
        event.recipientIds().forEach(recipientId -> safely(() -> notifications.create(recipientId,
                NotificationEventType.SESSION_SCHEDULED, title, body, "MENTOR_SESSION", event.sessionId())));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliverableSubmitted(DeliverableSubmittedEvent event) {
        event.mentorIds().forEach(mentorId -> safely(() -> notifications.create(mentorId,
                NotificationEventType.DELIVERABLE_SUBMITTED, "Nuevo entregable para evaluar",
                "El equipo envió un entregable del proyecto '" + event.projectName() + "'.",
                "DELIVERABLE", event.deliverableId())));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deliverableEvaluated(DeliverableEvaluatedEvent event) {
        event.participantIds().forEach(participantId -> safely(() -> notifications.create(participantId,
                NotificationEventType.PROJECT_FEEDBACK, "Entregable evaluado",
                "El mentor evaluó un entregable del proyecto '" + event.projectName() + "'.",
                "DELIVERABLE", event.deliverableId())));
    }

    private void safely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            LOGGER.error("No se pudo registrar una notificación", exception);
        }
    }
}
