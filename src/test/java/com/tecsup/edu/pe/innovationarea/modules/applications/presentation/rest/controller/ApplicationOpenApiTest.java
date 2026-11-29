package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyApplicationHistoryUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationOpenApiTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetMyApplicationHistoryUseCase getMyApplicationHistoryUseCase;

    @MockitoBean
    private GetMyReferralsUseCase getMyReferralsUseCase;

    @Test
    void documentsSprintSevenOperationsInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs/project-applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/event-editions/{editionId}/applications/requirements'].get.summary")
                        .value("Consultar requisitos para postular"))
                .andExpect(jsonPath("$.paths['/v1/event-editions/{editionId}/applications/pitch-competition/open-call'].post.summary")
                        .value("Enviar postulacion a una convocatoria de Pitch Competition"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}/documents'].post.summary")
                        .value("Adjuntar un documento a mi postulacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/me/{applicationId}'].get.summary")
                        .value("Ver el detalle de mi postulacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/me/history'].get.summary")
                        .value("Ver el historial de mis postulaciones"))
                .andExpect(jsonPath("$.paths['/v1/applications/referrals/me'].get.summary")
                        .value("Listar mis postulaciones referidas"))
                .andExpect(jsonPath("$.paths['/v1/applications/referrals/{applicationId}'].get.summary")
                        .value("Ver el detalle de mi referido"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}'].patch.summary")
                        .value("Editar mi postulacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}/withdraw'].post.summary")
                        .value("Retirar mi postulacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}'].delete.summary")
                        .value("Retirar mi postulacion mediante borrado logico"))
                .andExpect(jsonPath("$.paths['/v1/applications'].get.summary")
                        .value("Listar y filtrar postulaciones para revision"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}/review'].post.summary")
                        .value("Cambiar estado u observar una postulacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}/resubmit'].post.summary")
                        .value("Reenviar mi postulacion observada"))
                .andExpect(jsonPath("$.components.schemas.ApplicationRequirementsResponse.properties.maxTeamSize").exists())
                .andExpect(jsonPath("$.components.schemas.ApplicationRequirementsResponse.properties.documentRequirements").exists())
                .andExpect(jsonPath("$.components.schemas.ProjectApplicationSummaryResponse.properties.availableActions").exists());
    }

    @Test
    void protectsParticipantDetailWithJwt() throws Exception {
        mockMvc.perform(get("/v1/applications/me/{applicationId}", java.util.UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returnsEnrichedHistoryForTableUi() throws Exception {
        when(getMyApplicationHistoryUseCase.get(any())).thenReturn(new PagedResult<>(
                List.of(summary()), 0, 20, 1, 1, true, true));

        mockMvc.perform(get("/v1/applications/me/history")
                        .with(authentication(authenticationToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].eventName").value("Pitch Competition"))
                .andExpect(jsonPath("$.data.content[0].editionName").value("Edicion 2026-II"))
                .andExpect(jsonPath("$.data.content[0].callTitle").value("Convocatoria 2026-II"))
                .andExpect(jsonPath("$.data.content[0].availableActions[0]").value("VIEW"))
                .andExpect(jsonPath("$.data.content[0].availableActions[1]").value("EDIT"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void teacherListsOnlyOwnReferralsAndStudentIsForbidden() throws Exception {
        when(getMyReferralsUseCase.get(any())).thenReturn(new PagedResult<>(
                List.of(summary()), 0, 20, 1, 1, true, true));

        var teacher = new AuthenticatedUser(USER_ID, "docente@tecsup.edu.pe", "session-teacher",
                Set.of("TEACHER"), Set.of("APPLICATION_READ_OWN"));
        mockMvc.perform(get("/v1/applications/referrals/me")
                        .with(authentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                                teacher, null, teacher.getAuthorities()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get("/v1/applications/referrals/me").with(authentication(authenticationToken())))
                .andExpect(status().isForbidden());
    }

    @Test
    void oldTeacherTokenCannotReviewInstitutionalApplications() throws Exception {
        var teacher = new AuthenticatedUser(USER_ID, "docente@tecsup.edu.pe", "old-session",
                Set.of("TEACHER"), Set.of("APPLICATION_REVIEW", "APPLICATION_ACCEPT"));
        var token = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                teacher, null, teacher.getAuthorities());
        UUID applicationId = UUID.randomUUID();

        mockMvc.perform(get("/v1/applications").with(authentication(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/v1/applications/{applicationId}", applicationId).with(authentication(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/v1/applications/{applicationId}/review", applicationId)
                        .with(authentication(token)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"UNDER_REVIEW\"}"))
                .andExpect(status().isForbidden());
    }

    private org.springframework.security.authentication.UsernamePasswordAuthenticationToken authenticationToken() {
        var principal = new AuthenticatedUser(USER_ID, "piero@tecsup.edu.pe", "session-s8",
                Set.of("STUDENT"), Set.of("APPLICATION_READ_OWN"));
        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
    }

    private ProjectApplicationSummaryResult summary() {
        Instant now = Instant.parse("2026-09-26T22:00:00Z");
        return new ProjectApplicationSummaryResult(UUID.randomUUID(), "Propuesta sostenible", "OPEN_CALL",
                "SUBMITTED", "Pitch Competition", "Edicion 2026-II", "Convocatoria 2026-II", null,
                "Piero De la Cruz", UUID.randomUUID(), UUID.randomUUID(), null, null, "LIMA", "SOFTWARE",
                USER_ID, null, null, 3, 2, now, now, now);
    }
}
