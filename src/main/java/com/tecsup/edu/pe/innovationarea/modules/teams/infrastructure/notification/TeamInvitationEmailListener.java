package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TeamInvitationEmailListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeamInvitationEmailListener.class);

    private final JdbcTemplate jdbcTemplate;
    private final EmailSenderPort emailSender;

    public TeamInvitationEmailListener(JdbcTemplate jdbcTemplate, EmailSenderPort emailSender) {
        this.jdbcTemplate = jdbcTemplate;
        this.emailSender = emailSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(TeamInvitationNotificationEvent event) {
        if (!event.sendEmail()) {
            return;
        }

        try {
            var addresses = jdbcTemplate.query(
                    "SELECT email FROM auth.users WHERE id = ?",
                    (row, index) -> row.getString("email"), event.invitedUserId());
            if (addresses.isEmpty() || addresses.getFirst() == null || addresses.getFirst().isBlank()) {
                LOGGER.warn("Sin correo institucional para la invitación {}", event.invitationId());
                return;
            }

            String text = "Recibiste una invitación para unirte al equipo «" + event.teamName() +
                    "». Ingresa a TECSUP Innovación y abre Notificaciones para responder.";
            emailSender.send(new EmailMessage(addresses.getFirst(), "Invitación a un equipo - TECSUP Innovación", null, text));
        } catch (RuntimeException exception) {
            LOGGER.error("No se pudo enviar el correo de la invitación {}", event.invitationId(), exception);
        }
    }
}
