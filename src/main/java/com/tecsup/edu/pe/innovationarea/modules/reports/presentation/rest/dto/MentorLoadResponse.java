package com.tecsup.edu.pe.innovationarea.modules.reports.presentation.rest.dto;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

public record MentorLoadResponse(
        @Schema(description = "Docente autenticado al que pertenece el informe.") UUID mentorId,
        @Schema(description = "Primer día incluido, en UTC; puede ser nulo.") LocalDate from,
        @Schema(description = "Último día incluido, en UTC; puede ser nulo.") LocalDate to,
        @Schema(description = "Proyectos distintos asignados al docente durante el período.") long assignedProjects,
        @Schema(description = "Sesiones no canceladas del docente, según fecha de inicio.") long sessions,
        @Schema(description = "Feedback de mentor no eliminado, según fecha de creación.") long feedback,
        @Schema(description = "Evaluaciones de entregables y evaluaciones de proyecto realizadas por el docente.") long evaluations
) {
    public static MentorLoadResponse from(MentorLoadReport data) {
        return new MentorLoadResponse(data.mentorId(), data.from(), data.to(), data.assignedProjects(),
                data.sessions(), data.feedback(), data.evaluations());
    }
}
