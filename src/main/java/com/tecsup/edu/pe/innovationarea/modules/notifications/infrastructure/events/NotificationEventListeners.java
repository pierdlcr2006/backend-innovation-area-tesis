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
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification.SessionClosedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.event.MentorAssignmentRespondedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.event.TeamInvitationRespondedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification.ApplicationSubmittedNotificationEvent;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase.ApplicantAccessEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.UUID;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListeners {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationEventListeners.class);

    private final NotificationUseCase notifications;

    private final JdbcTemplate jdbc;

    public NotificationEventListeners(NotificationUseCase notifications, JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.notifications = notifications;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void applicantAccess(ApplicantAccessEvent event) {
        if (!event.requested()) {
            safely(() -> notifications.create(event.userId(), NotificationEventType.APPLICANT_ACCESS_DECIDED,
                    event.approved() ? "Acceso como postulante aprobado" : "Solicitud de acceso rechazada",
                    event.approved() ? "Ya puedes postular desde tu inicio." : "Consulta el motivo y, si corresponde, vuelve a solicitar acceso.",
                    "APPLICANT_ACCESS", event.requestId()));
            return;
        }
        safely(() -> jdbc.query("""
                SELECT DISTINCT u.id FROM auth.users u
                JOIN auth.user_roles ur ON ur.user_id = u.id
                JOIN auth.roles r ON r.id = ur.role_id AND r.active
                JOIN auth.role_permissions rp ON rp.role_id = r.id
                JOIN auth.permissions p ON p.id = rp.permission_id AND p.active
                WHERE u.status = 'ACTIVE' AND r.code = 'ADMIN' AND p.code = 'ROLE_ASSIGN'
                """, (rs, index) -> rs.getObject("id", UUID.class))
                .forEach(id -> safely(() -> notifications.create(id, NotificationEventType.APPLICANT_ACCESS_REQUESTED,
                        "Nueva solicitud de acceso como postulante", "Hay una solicitud pendiente en la bandeja de administración.",
                        "APPLICANT_ACCESS", event.requestId()))));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void applicationStatus(ApplicationStatusNotificationEvent event) {
        safely(() -> notifications.create(event.recipientUserId(),
                event.referral() ? NotificationEventType.REFERRAL_STATUS : NotificationEventType.APPLICATION_STATUS,
                event.referral() ? "Estado del proyecto referido" : "Estado de postulación actualizado",
                (event.referral() ? "El proyecto referido" : "Tu postulación") + " '" + event.title() + "' cambió a "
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

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void applicationSubmitted(ApplicationSubmittedNotificationEvent event) {
        safely(() -> jdbc.query("""
                SELECT DISTINCT u.id
                  FROM auth.users u
                  JOIN auth.user_roles ur ON ur.user_id = u.id
                  JOIN auth.roles r ON r.id = ur.role_id AND r.active
                  JOIN auth.role_permissions rp ON rp.role_id = r.id
                  JOIN auth.permissions p ON p.id = rp.permission_id AND p.active
                 WHERE u.status = 'ACTIVE' AND r.code IN ('ADMIN', 'INNOVATION_ADMIN')
                   AND p.code = 'APPLICATION_REVIEW' AND u.id <> ?
                """, (rs, index) -> rs.getObject("id", UUID.class), event.actorId())
                .forEach(recipient -> safely(() -> notifications.create(recipient,
                        NotificationEventType.APPLICATION_SUBMITTED,
                        event.resubmitted() ? "Postulación reenviada" : "Nueva postulación para revisar",
                        "La postulación «" + event.title() + "» está pendiente de revisión.",
                        "APPLICATION", event.applicationId()))));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void mentorResponded(MentorAssignmentRespondedNotificationEvent event) {
        safely(() -> notifications.create(event.recipientId(), NotificationEventType.MENTOR_ASSIGNMENT_RESPONDED,
                event.accepted() ? "Mentoría aceptada" : "Mentoría rechazada",
                "El docente " + (event.accepted() ? "aceptó" : "rechazó") + " la invitación de «" + event.projectName() + "».",
                "PROJECT", event.projectId()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void teamInvitationResponded(TeamInvitationRespondedNotificationEvent event) {
        safely(() -> notifications.create(event.recipientId(), NotificationEventType.TEAM_INVITATION_RESPONDED,
                event.accepted() ? "Invitación de equipo aceptada" : "Invitación de equipo rechazada",
                "La persona invitada " + (event.accepted() ? "se unió al equipo «" : "rechazó la invitación del equipo «")
                        + event.teamName() + "».", "TEAM", event.teamId()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sessionClosed(SessionClosedNotificationEvent event) {
        var type = event.cancelled() ? NotificationEventType.SESSION_CANCELLED : NotificationEventType.SESSION_COMPLETED;
        String title = event.cancelled() ? "Sesión de asesoría cancelada" : "Sesión de asesoría finalizada";
        String body = "La sesión del proyecto «" + event.projectName() + "» "
                + (event.cancelled() ? "fue cancelada." : "finalizó. Puedes consultar su detalle.");
        event.recipientIds().forEach(recipient -> safely(() -> notifications.create(recipient, type,
                title, body, "MENTOR_SESSION", event.sessionId())));
    }

    private void safely(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            LOGGER.error("No se pudo registrar una notificación", exception);
        }
    }
}
