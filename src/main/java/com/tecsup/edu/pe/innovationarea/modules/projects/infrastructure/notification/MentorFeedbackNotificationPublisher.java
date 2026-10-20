package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorFeedbackNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.Set;

@Component
public class MentorFeedbackNotificationPublisher implements MentorFeedbackNotificationPort {

    private final ApplicationEventPublisher events;

    public MentorFeedbackNotificationPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void notifyParticipants(UUID projectId, Set<UUID> recipientIds, String projectName) {
        events.publishEvent(new MentorFeedbackNotificationEvent(projectId, Set.copyOf(recipientIds), projectName));
    }
}
