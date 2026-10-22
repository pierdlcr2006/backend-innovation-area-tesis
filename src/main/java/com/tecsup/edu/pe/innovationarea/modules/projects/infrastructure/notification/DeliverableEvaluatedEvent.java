package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.Set;
import java.util.UUID;

public record DeliverableEvaluatedEvent(UUID projectId, UUID deliverableId, String projectName,
                                        Set<UUID> participantIds) {
}
