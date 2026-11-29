package com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail;

import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
@ConditionalOnProperty(prefix = "shared.mail", name = "provider", havingValue = "log", matchIfMissing = true)
public class LoggingEmailSenderAdapter implements EmailSenderPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingEmailSenderAdapter.class);
    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");

    @Override
    public void send(EmailMessage message) {
        LOGGER.info("Transactional email using LOG provider. to={}, subject={}, firstUrl={}",
                message.to(), message.subject(), firstUrl(message.textBody()));
        LOGGER.info("Transactional email body. to={}, subject={}, textBody={}",
                message.to(), message.subject(), message.textBody());
    }

    private String firstUrl(String textBody) {
        if (textBody == null || textBody.isBlank()) {
            return null;
        }
        var matcher = URL_PATTERN.matcher(textBody);
        return matcher.find() ? matcher.group() : null;
    }
}
