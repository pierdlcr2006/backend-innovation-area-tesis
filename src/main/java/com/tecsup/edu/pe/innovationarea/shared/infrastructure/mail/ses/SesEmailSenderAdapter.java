package com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail.ses;

import com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail.MailProperties;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.Destination;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.Message;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;

@Component
@ConditionalOnProperty(prefix = "shared.mail", name = "provider", havingValue = "ses")
public class SesEmailSenderAdapter implements EmailSenderPort {

    private static final String CHARSET = "UTF-8";

    private final SesV2Client sesClient;
    private final MailProperties properties;

    public SesEmailSenderAdapter(SesV2Client sesClient, MailProperties properties) {
        this.sesClient = sesClient;
        this.properties = properties;
    }

    @Override
    public void send(EmailMessage message) {
        SendEmailRequest.Builder request = SendEmailRequest.builder()
                .fromEmailAddress(properties.formattedFrom())
                .destination(Destination.builder().toAddresses(message.to()).build())
                .content(EmailContent.builder()
                        .simple(Message.builder()
                                .subject(content(message.subject()))
                                .body(body(message))
                                .build())
                        .build());

        if (properties.replyTo() != null) {
            request.replyToAddresses(properties.replyTo());
        }

        sesClient.sendEmail(request.build());
    }

    private Body body(EmailMessage message) {
        Body.Builder builder = Body.builder().text(content(message.textBody()));
        if (message.htmlBody() != null && !message.htmlBody().isBlank()) {
            builder.html(content(message.htmlBody()));
        }
        return builder.build();
    }

    private Content content(String value) {
        return Content.builder().charset(CHARSET).data(value).build();
    }
}
