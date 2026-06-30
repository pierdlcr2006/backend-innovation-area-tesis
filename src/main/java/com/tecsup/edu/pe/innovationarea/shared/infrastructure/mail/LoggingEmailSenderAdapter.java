package com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail;

import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "shared.mail", name = "provider", havingValue = "log", matchIfMissing = true)
public class LoggingEmailSenderAdapter implements EmailSenderPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingEmailSenderAdapter.class);

    @Override
    public void send(EmailMessage message) {
        LOGGER.info("Transactional email queued for logging provider. to={}, subject={}, textBody={}",
                message.to(), message.subject(), message.textBody());
    }
}
