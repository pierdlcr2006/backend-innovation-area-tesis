package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.event;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpProjectEventPublisherAdapter implements ProjectEventPublisherPort {

    @Override
    public void publishProjectChanged(UUID projectId, String eventType) {
    }
}
