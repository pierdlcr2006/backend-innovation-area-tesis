package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ProjectMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectMessageApiTest {
    @Autowired MockMvc mvc;
    @MockitoBean ProjectMessagesUseCase messages;
    @MockitoBean ProjectRepositoryPort projects;

    @Test
    void documentsAndScopesProjectPollingAndSending() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID mentorId = UUID.randomUUID();
        UUID outsiderId = UUID.randomUUID();
        Project project = mock(Project.class);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(project.hasActiveMember(new UserId(mentorId), ProjectMemberRole.MENTOR)).thenReturn(true);
        var message = new ProjectMessage(UUID.randomUUID(), projectId, mentorId, "Docente", "Hola equipo",
                Instant.parse("2026-10-21T12:00:00Z"), List.of());
        when(messages.list(projectId, mentorId, null, 50)).thenReturn(List.of(message));
        when(messages.send(eq(projectId), eq(mentorId), eq("Hola equipo"), any())).thenReturn(message);
        String path = "/v1/projects/" + projectId + "/messages";

        mvc.perform(get("/v3/api-docs/innovation-projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/messages'].get.summary")
                        .value("Consultar mensajes del proyecto"));
        mvc.perform(get(path).with(authentication(teacher(outsiderId))))
                .andExpect(status().isForbidden());
        mvc.perform(get(path).with(authentication(teacher(mentorId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].text").value("Hola equipo"))
                .andExpect(jsonPath("$.data.nextCursor").value(message.id().toString()));
        mvc.perform(post(path).with(authentication(teacher(mentorId))).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Hola equipo\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.authorName").value("Docente"));
    }

    private UsernamePasswordAuthenticationToken teacher(UUID id) {
        var user = new AuthenticatedUser(id, "mentor@tecsup.edu.pe", "session", Set.of("TEACHER"),
                Set.of("PROJECT_READ", "PROJECT_COMMENT_CREATE"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
