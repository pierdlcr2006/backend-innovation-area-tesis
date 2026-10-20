package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MentorAssignmentNotificationPublisher implements MentorAssignmentNotificationPort {
    private final ApplicationEventPublisher events;

    public MentorAssignmentNotificationPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void notifyMentor(UUID projectId, UUID mentorUserId, String projectName) {
        events.publishEvent(new MentorAssignmentNotificationEvent(projectId, mentorUserId, projectName));
    }
}
