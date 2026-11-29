package com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        @Schema(description = "Evento que originó el aviso.") String eventType,
        String title,
        String body,
        @Schema(description = "Recurso que abre el aviso: APPLICATION, TEAM_INVITATION, PROJECT o SESSION según el evento.") String referenceType,
        @Schema(description = "Identificador del recurso abrible según referenceType; puede faltar en recordatorios generales.") UUID referenceId,
        boolean read,
        boolean archived,
        Instant readAt,
        Instant archivedAt,
        Instant createdAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.id(), notification.eventType().name(), notification.title(),
                notification.body(), notification.referenceType(), notification.referenceId(), notification.read(),
                notification.archived(), notification.readAt(), notification.archivedAt(), notification.createdAt());
    }
}
