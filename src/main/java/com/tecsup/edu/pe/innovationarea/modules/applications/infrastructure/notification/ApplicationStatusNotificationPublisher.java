package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ApplicationStatusNotificationPublisher implements ApplicationStatusNotificationPort {

    private final ApplicationEventPublisher publisher;

    public ApplicationStatusNotificationPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void notifyReviewers(UUID applicationId, UUID actorId, String title, boolean resubmitted) {
        publisher.publishEvent(new ApplicationSubmittedNotificationEvent(applicationId, actorId, title, resubmitted));
    }

    @Override
    public void notifyReferrer(UUID applicationId, UUID recipientUserId, String title, String status, String comments) {
        publisher.publishEvent(new ApplicationStatusNotificationEvent(applicationId, recipientUserId, title,
                status, comments, true));
    }

    @Override
    public void notifyRecipient(UUID applicationId, UUID recipientUserId, String title, String status, String comments) {
        publisher.publishEvent(new ApplicationStatusNotificationEvent(applicationId, recipientUserId,
                title, status, comments));
    }
}
