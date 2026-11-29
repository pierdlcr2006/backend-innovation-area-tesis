package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.push;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPushPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseNotificationPushAdapter implements NotificationPushPort {

    private final ConcurrentHashMap<UUID, Set<SseEmitter>> connections = new ConcurrentHashMap<>();

    public SseEmitter subscribe(UUID userId) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        connections.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet()).add(emitter);
        Runnable cleanup = () -> remove(userId, emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ignored -> cleanup.run());
        send(userId, emitter, SseEmitter.event().name("connected").data("Conectado al centro de notificaciones"));
        return emitter;
    }

    @Override
    public void publish(Notification notification) {
        for (SseEmitter emitter : connections.getOrDefault(notification.userId(), Set.of())) {
            send(notification.userId(), emitter, SseEmitter.event().id(notification.id().toString())
                    .name("notification").data(notification));
        }
    }

    @Scheduled(fixedRate = 25_000)
    public void heartbeat() {
        connections.forEach((userId, emitters) -> emitters.forEach(emitter ->
                send(userId, emitter, SseEmitter.event().comment("ping"))));
    }

    private void send(UUID userId, SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException exception) {
            remove(userId, emitter);
            emitter.completeWithError(exception);
        }
    }

    private void remove(UUID userId, SseEmitter emitter) {
        Set<SseEmitter> emitters = connections.get(userId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                connections.remove(userId, emitters);
            }
        }
    }
}
