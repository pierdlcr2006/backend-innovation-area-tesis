package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.DeliverableNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.UUID;

@Component
public class DeliverableNotificationPublisher implements DeliverableNotificationPort {
    private final ApplicationEventPublisher events;

    public DeliverableNotificationPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void submitted(UUID projectId, UUID deliverableId, String projectName, Set<UUID> mentorIds) {
        events.publishEvent(new DeliverableSubmittedEvent(projectId, deliverableId, projectName, Set.copyOf(mentorIds)));
    }

    @Override
    public void evaluated(UUID projectId, UUID deliverableId, String projectName, Set<UUID> participantIds) {
        events.publishEvent(new DeliverableEvaluatedEvent(projectId, deliverableId, projectName,
                Set.copyOf(participantIds)));
    }
}
