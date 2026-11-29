package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectMentoringResponse(
        @Schema(description = "Identificador del proyecto.") UUID projectId,
        @Schema(description = "Nombre del proyecto.") String projectName,
        @Schema(description = "Estado actual del proyecto.") String status,
        @Schema(description = "Mentores activos asignados al proyecto.") List<ProjectMemberResponse> mentors,
        @Schema(description = "Hitos del cronograma, ordenados por índice.") List<ProjectStageResponse> stages,
        @Schema(description = "Feedback registrado por los mentores, en orden cronológico.") List<ProjectCommentResponse> feedback,
        @Schema(description = "Fecha de la última actualización del proyecto.") Instant updatedAt
) {
}
