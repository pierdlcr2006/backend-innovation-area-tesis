package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.event;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import org.springframework.stereotype.Component;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

@Component
public class ProjectEventPublisher implements ProjectEventPublisherPort {
    private final ApplicationEventPublisher events;

    public ProjectEventPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void mentorResponded(UUID projectId, UUID recipientId, String projectName, boolean accepted) {
        events.publishEvent(new MentorAssignmentRespondedNotificationEvent(projectId, recipientId, projectName, accepted));
    }

    @Override
    public void publishProjectChanged(UUID projectId, String eventType) {
    }
}
