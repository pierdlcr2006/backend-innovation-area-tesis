package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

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
                .andExpect(jsonPath("$.components.schemas.ApplicationRequirementsResponse.properties.maxTeamSize").exists())
                .andExpect(jsonPath("$.components.schemas.ApplicationRequirementsResponse.properties.documentRequirements").exists());
    }

    @Test
    void protectsParticipantDetailWithJwt() throws Exception {
        mockMvc.perform(get("/v1/applications/me/{applicationId}", java.util.UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
}
