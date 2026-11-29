package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectMentoringResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectMentoringUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddStageFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectMentoringSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectRepositoryPort projects;

    @MockitoBean
    private GetProjectMentoringUseCase mentoring;

    @MockitoBean
    private AddMentorFeedbackUseCase feedback;

    @MockitoBean
    private ManageMentorFeedbackUseCase manageFeedback;

    @MockitoBean
    private AddStageFeedbackUseCase stageFeedback;

    @Test
    void onlyMembersCanReadAndOnlyMentorCanWriteFeedback() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID mentorId = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(),
                new UserId(ownerId), now);
        project.addMember(new UserId(mentorId), ProjectMemberRole.MENTOR, new UserId(ownerId), now);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(mentoring.get(project.id().value())).thenReturn(new ProjectMentoringResult(project.id().value(),
                "Proyecto", "DRAFT", List.of(), List.of(), List.of(), now));
        when(feedback.add(any())).thenReturn(new ProjectCommentResult(UUID.randomUUID(), mentorId,
                "Revisar prototipo", "MENTOR_FEEDBACK", now));
        UUID feedbackId = UUID.randomUUID();
        UUID stageId = UUID.randomUUID();
        when(stageFeedback.add(any())).thenReturn(new ProjectCommentResult(feedbackId, mentorId,
                "Revisar prototipo", "MENTOR_FEEDBACK", now, null, stageId, List.of()));
        when(manageFeedback.edit(project.id().value(), feedbackId, mentorId, "Texto corregido"))
                .thenReturn(new ProjectCommentResult(feedbackId, mentorId, "Texto corregido",
                        "MENTOR_FEEDBACK", now, now.plusSeconds(30)));
        String path = "/v1/projects/" + project.id().value() + "/mentoring";

        mockMvc.perform(get(path).with(authentication(auth(UUID.randomUUID()))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path).with(authentication(auth(ownerId))))
                .andExpect(status().isOk());
        mockMvc.perform(post(path + "/feedback").with(authentication(auth(ownerId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Revisar prototipo\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(path + "/feedback").with(authentication(auth(mentorId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Revisar prototipo\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.kind").value("MENTOR_FEEDBACK"));
        mockMvc.perform(patch(path + "/feedback/" + feedbackId).with(authentication(auth(ownerId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Texto corregido\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch(path + "/feedback/" + feedbackId).with(authentication(auth(mentorId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Texto corregido\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.editedAt").exists());
        mockMvc.perform(delete(path + "/feedback/" + feedbackId).with(authentication(auth(ownerId))))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(path + "/feedback/" + feedbackId).with(authentication(auth(mentorId))))
                .andExpect(status().isNoContent());
        String stagePath = "/v1/projects/" + project.id().value() + "/stages/" + stageId + "/feedback";
        mockMvc.perform(post(stagePath).with(authentication(auth(ownerId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Revisar prototipo\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(stagePath).with(authentication(auth(mentorId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Revisar prototipo\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.stageId").value(stageId.toString()));
        mockMvc.perform(multipart(stagePath).file(new MockMultipartFile("files", "evidencia.pdf",
                                "application/pdf", new byte[]{1, 2, 3})).param("content", "Revisar prototipo")
                        .with(authentication(auth(mentorId))))
                .andExpect(status().isCreated());
    }

    private UsernamePasswordAuthenticationToken auth(UUID id) {
        AuthenticatedUser user = new AuthenticatedUser(id, "user@example.com", "session", Set.of(),
                Set.of("PROJECT_READ", "PROJECT_COMMENT_CREATE"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
