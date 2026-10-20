package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
public class ApplicationStatusEmailListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationStatusEmailListener.class);

    private final JdbcTemplate jdbcTemplate;
    private final EmailSenderPort emailSender;

    public ApplicationStatusEmailListener(JdbcTemplate jdbcTemplate, EmailSenderPort emailSender) {
        this.jdbcTemplate = jdbcTemplate;
        this.emailSender = emailSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(ApplicationStatusNotificationEvent event) {
        List<String> addresses = jdbcTemplate.query("""
                SELECT COALESCE(NULLIF(email, ''), personal_email) AS recipient
                  FROM auth.users
                 WHERE id = ?
                """, (rs, rowNum) -> rs.getString("recipient"), event.applicantUserId());
        if (addresses.isEmpty() || addresses.getFirst() == null) {
            LOGGER.warn("No se encontro correo para notificar la postulacion {}", event.applicationId());
            return;
        }
        String text = "Tu postulación '" + event.title() + "' cambió al estado "
                + ApplicationStatus.valueOf(event.status()).label() + "."
                + (event.comments() == null ? "" : "\nObservación: " + event.comments())
                + "\nConsulta el detalle de la postulación en la plataforma.";
        try {
            emailSender.send(new EmailMessage(addresses.getFirst(),
                    "Actualización de postulación - TECSUP Innovación", null, text));
        } catch (RuntimeException exception) {
            LOGGER.error("No se pudo enviar la notificacion de la postulacion {}", event.applicationId(), exception);
        }
    }
}
