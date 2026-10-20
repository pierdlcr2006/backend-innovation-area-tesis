package com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;
import com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.push.SseNotificationPushAdapter;
import com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.dto.NotificationPageResponse;
import com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.dto.SetNotificationPreferenceRequest;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/notifications")
@Tag(name = "Notificaciones", description = "Alertas personales, historial, preferencias y canal en tiempo real.")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationUseCase notifications;
    private final SseNotificationPushAdapter stream;

    public NotificationController(NotificationUseCase notifications, SseNotificationPushAdapter stream) {
        this.notifications = notifications;
        this.stream = stream;
    }

    @GetMapping
    @Operation(summary = "Ver centro de notificaciones", description = "Lista solo los avisos no archivados del usuario autenticado. read=true/false filtra el estado; unreadCount siempre cuenta todos los no leídos activos.")
    public ResponseEntity<ApiResponse<NotificationPageResponse>> center(@RequestParam(required = false) Boolean read,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(NotificationPageResponse.from(
                notifications.center(actor.id(), read, page, size))));
    }

    @GetMapping("/history")
    @Operation(summary = "Ver historial de avisos", description = "Incluye avisos activos y archivados del usuario autenticado, ordenados del más reciente al más antiguo.")
    public ResponseEntity<ApiResponse<NotificationPageResponse>> history(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(NotificationPageResponse.from(
                notifications.history(actor.id(), page, size))));
    }

    @PatchMapping("/{notificationId:[0-9a-fA-F\\-]{36}}/read")
    @Operation(summary = "Marcar aviso como leído", description = "Actualiza únicamente un aviso propio. Repetir la operación es seguro.")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable UUID notificationId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        notifications.markRead(notificationId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Marcar todos los avisos como leídos", description = "Marca los avisos no leídos y no archivados del usuario autenticado; devuelve cuántos cambiaron.")
    public ResponseEntity<ApiResponse<Integer>> markAllRead(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(notifications.markAllRead(actor.id())));
    }

    @PatchMapping("/{notificationId:[0-9a-fA-F\\-]{36}}/archive")
    @Operation(summary = "Archivar aviso", description = "Quita un aviso propio del centro sin borrarlo del historial.")
    public ResponseEntity<ApiResponse<Void>> archive(@PathVariable UUID notificationId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        notifications.archive(notificationId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/preferences")
    @Operation(summary = "Consultar preferencias de alertas", description = "Devuelve los eventos configurables, incluidos los de mentoría, referidos, entregables y sesiones. Por defecto todos están habilitados. Los eventos de sesiones, entregables y retrasos se emitirán al implementar sus flujos en P2/P3.")
    public ResponseEntity<ApiResponse<List<NotificationPreference>>> preferences(
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(notifications.preferences(actor.id())));
    }

    @PutMapping("/preferences/{eventType}")
    @Operation(summary = "Configurar alertas por evento", description = "Activa o desactiva nuevas alertas en la plataforma y SSE de un evento para el usuario autenticado. No cambia avisos existentes ni correos transaccionales.")
    public ResponseEntity<ApiResponse<Void>> setPreference(@PathVariable String eventType,
            @Valid @RequestBody SetNotificationPreferenceRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        notifications.setPreference(actor.id(), NotificationEventType.parse(eventType), request.enabled());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Recibir alertas en tiempo real", description = "Abre un flujo SSE autenticado con Bearer JWT. Emite eventos notification y comentarios ping; reconecte el cliente y consulte el centro para recuperar avisos perdidos.")
    public SseEmitter stream(@AuthenticationPrincipal AuthenticatedUser actor) {
        return stream.subscribe(actor.id());
    }
}
