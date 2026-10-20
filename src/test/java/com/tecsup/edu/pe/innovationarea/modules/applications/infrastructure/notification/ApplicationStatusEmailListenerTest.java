package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ApplicationStatusEmailListenerTest {

    @Test
    void emailShowsHumanReadableStatusAndReviewerComment() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:application_status_email;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA auth");
        jdbc.execute("CREATE TABLE auth.users (id UUID, email VARCHAR(180), personal_email VARCHAR(180))");
        UUID applicantId = UUID.randomUUID();
        jdbc.update("INSERT INTO auth.users VALUES (?, 'alumna@tecsup.edu.pe', NULL)", applicantId);
        EmailSenderPort sender = mock(EmailSenderPort.class);

        new ApplicationStatusEmailListener(jdbc, sender).send(new ApplicationStatusNotificationEvent(
                UUID.randomUUID(), applicantId, "Propuesta", "OBSERVED", "Corrige el resumen"));

        var message = ArgumentCaptor.forClass(EmailMessage.class);
        verify(sender).send(message.capture());
        assertThat(message.getValue().textBody()).contains("Observada", "Observación: Corrige el resumen")
                .doesNotContain("OBSERVED");
    }
}
