package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.SessionNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class SessionNotificationPublisher implements SessionNotificationPort {
    private final ApplicationEventPublisher events;

    public SessionNotificationPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void closed(UUID sessionId, Set<UUID> recipientIds, String projectName, boolean cancelled) {
        events.publishEvent(new SessionClosedNotificationEvent(sessionId, Set.copyOf(recipientIds), projectName, cancelled));
    }

    @Override
    public void scheduled(UUID projectId, UUID sessionId, Set<UUID> recipientIds, String projectName,
                          Instant startsAt, boolean rescheduled) {
        events.publishEvent(new SessionScheduledNotificationEvent(projectId, sessionId, Set.copyOf(recipientIds),
                projectName, startsAt, rescheduled));
    }
}
