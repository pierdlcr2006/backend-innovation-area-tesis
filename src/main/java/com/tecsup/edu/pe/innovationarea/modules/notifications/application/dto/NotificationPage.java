package com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;

import java.util.List;

public record NotificationPage(List<Notification> content, int page, int size, long totalElements,
                               long unreadCount, boolean hasNext) {
}
