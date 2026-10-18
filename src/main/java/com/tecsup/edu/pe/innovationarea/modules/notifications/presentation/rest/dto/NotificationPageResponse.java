package com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record NotificationPageResponse(
        List<NotificationResponse> content,
        int page,
        int size,
        long totalElements,
        @Schema(description = "Avisos no leídos y no archivados del usuario, independientemente del filtro de esta página.")
        long unreadCount,
        boolean hasNext
) {
    public static NotificationPageResponse from(NotificationPage page) {
        return new NotificationPageResponse(page.content().stream().map(NotificationResponse::from).toList(),
                page.page(), page.size(), page.totalElements(), page.unreadCount(), page.hasNext());
    }
}
