package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.Set;
import java.util.UUID;

public record DeliverableSubmittedEvent(UUID projectId, UUID deliverableId, String projectName,
                                        Set<UUID> mentorIds) {
}
