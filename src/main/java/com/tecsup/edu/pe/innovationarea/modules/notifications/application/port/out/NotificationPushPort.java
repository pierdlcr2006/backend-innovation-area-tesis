package com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;

public interface NotificationPushPort {

    void publish(Notification notification);
}
