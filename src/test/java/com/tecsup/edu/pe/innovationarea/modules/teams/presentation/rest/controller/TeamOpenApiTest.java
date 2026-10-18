package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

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
class TeamOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void documentsTeamHistoryAndTimelineInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/teams'].get.summary").value("Buscar equipos"))
                .andExpect(jsonPath("$.paths['/v1/teams/{teamId}'].get.summary").value("Ver detalle de equipo"))
                .andExpect(jsonPath("$.paths['/v1/teams/{teamId}/timeline'].get.summary")
                        .value("Ver linea de tiempo del equipo"))
                .andExpect(jsonPath("$.paths['/v1/teams/{teamId}/members/{userId}/history'].get.summary")
                        .value("Ver historial de un integrante"))
                .andExpect(jsonPath("$.components.schemas.TeamActivityResponse.properties.targetUserId").exists());
    }
}
