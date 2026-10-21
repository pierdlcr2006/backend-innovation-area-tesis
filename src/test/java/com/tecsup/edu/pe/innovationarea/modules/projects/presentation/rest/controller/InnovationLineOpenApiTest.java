package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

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
class InnovationLineOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void documentsCatalogOperationsInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/projects/innovation-lines'].get.summary")
                        .value("Listar lineas de innovacion activas"))
                .andExpect(jsonPath("$.paths['/v1/projects/innovation-lines'].post.summary")
                        .value("Crear linea de innovacion"))
                .andExpect(jsonPath("$.paths['/v1/projects/innovation-lines/{lineId}'].put.summary")
                        .value("Modificar linea de innovacion"))
                .andExpect(jsonPath("$.paths['/v1/applications/{applicationId}/team'].post.summary")
                        .value("Crear equipo desde mi postulacion"))
                .andExpect(jsonPath("$.paths['/v1/teams/{teamId}/grouping-suggestions'].get.summary")
                        .value("Sugerir estudiantes para agrupar"))
                .andExpect(jsonPath("$.components.schemas.InnovationLineResponse.properties.updatedAt").exists());
    }

    @Test
    void documentsProjectManagementInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/projects'].post.summary").value("Crear proyecto"))
                .andExpect(jsonPath("$.paths['/v1/projects'].get.summary").value("Buscar proyectos"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}'].get.summary")
                        .value("Ver detalle del proyecto"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/status'].patch.summary")
                        .value("Cambiar estado del proyecto"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/stages'].post.summary")
                        .value("Agregar hito"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/stages/{stageId}/feedback'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/documents/upload'].post.summary")
                        .value("Subir documento"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentor'].put.summary")
                        .value("Invitar a un docente como mentor"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentor/accept'].post.summary")
                        .value("Aceptar una mentoría"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentor/reject'].post.summary")
                        .value("Rechazar una mentoría"))
                .andExpect(jsonPath("$.paths['/v1/mentors/me/assignments'].get.summary")
                        .value("Ver mis invitaciones de mentoría"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentoring'].get.summary")
                        .value("Consultar seguimiento de mentoría"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentoring/feedback'].post.summary")
                        .value("Registrar feedback del mentor"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentoring/feedback/{feedbackId}'].patch.summary")
                        .value("Editar mi feedback de mentoría"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/mentoring/feedback/{feedbackId}'].delete.summary")
                        .value("Retirar mi feedback de mentoría"));
    }
}
