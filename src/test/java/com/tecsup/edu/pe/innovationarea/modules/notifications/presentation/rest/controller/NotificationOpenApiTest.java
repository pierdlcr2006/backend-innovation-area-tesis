package com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationUseCase notifications;

    @Test
    void documentsCenterHistoryReadArchivePreferencesAndStreamInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/notifications'].get.summary")
                        .value("Ver centro de notificaciones"))
                .andExpect(jsonPath("$.paths['/v1/notifications/history'].get.summary")
                        .value("Ver historial de avisos"))
                .andExpect(jsonPath("$.paths['/v1/notifications/{notificationId}/read'].patch.summary")
                        .value("Marcar aviso como leído"))
                .andExpect(jsonPath("$.paths['/v1/notifications/{notificationId}/archive'].patch.summary")
                        .value("Archivar aviso"))
                .andExpect(jsonPath("$.paths['/v1/notifications/preferences/{eventType}'].put.summary")
                        .value("Configurar alertas por evento"))
                .andExpect(jsonPath("$.paths['/v1/notifications/stream'].get.summary")
                        .value("Recibir alertas en tiempo real"));
    }

    @Test
    void onlyOwnNotificationsAreAddressedByHttp() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID notificationId = UUID.randomUUID();
        var item = new Notification(notificationId, userId, NotificationEventType.TEAM_INVITATION,
                "Invitación", "Únete al equipo", "TEAM", UUID.randomUUID(), null, null,
                Instant.parse("2026-10-17T10:00:00Z"));
        when(notifications.center(eq(userId), eq(false), eq(0), eq(20)))
                .thenReturn(new NotificationPage(List.of(item), 0, 20, 1, 1, false));
        var token = auth(userId);

        mockMvc.perform(get("/v1/notifications"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v1/notifications?read=false").with(authentication(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(1))
                .andExpect(jsonPath("$.data.content[0].eventType").value("TEAM_INVITATION"));
        mockMvc.perform(patch("/v1/notifications/" + notificationId + "/read").with(authentication(token)))
                .andExpect(status().isOk());
        verify(notifications).markRead(notificationId, userId);
        mockMvc.perform(put("/v1/notifications/preferences/TEAM_INVITATION").with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}"))
                .andExpect(status().isOk());
        verify(notifications).setPreference(userId, NotificationEventType.TEAM_INVITATION, false);
        mockMvc.perform(put("/v1/notifications/preferences/MENTOR_ASSIGNED").with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}"))
                .andExpect(status().isOk());
        verify(notifications).setPreference(userId, NotificationEventType.MENTOR_ASSIGNED, false);
    }

    private UsernamePasswordAuthenticationToken auth(UUID userId) {
        var user = new AuthenticatedUser(userId, "user@tecsup.edu.pe", "session", Set.of(), Set.of());
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
