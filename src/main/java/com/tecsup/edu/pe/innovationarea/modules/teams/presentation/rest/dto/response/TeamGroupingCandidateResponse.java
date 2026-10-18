package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Estudiante sugerido para integrar un equipo; la sugerencia no crea membresia ni invitacion")
public record TeamGroupingCandidateResponse(
        UUID userId,
        String fullName,
        String institutionalEmail,
        String campusCode,
        String careerCode,
        String areaCode,
        String photoUrl,
        @Schema(description = "Afinidad de 0 a 100: misma sede 50, carrera 30 y area 20", example = "80")
        int affinityScore
) {
}
