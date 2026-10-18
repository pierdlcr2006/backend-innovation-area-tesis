package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record PublicUserProfileResponse(
        @Schema(description = "Identificador del participante.") UUID id,
        @Schema(description = "Nombres del participante.") String firstName,
        @Schema(description = "Apellidos del participante.") String lastName,
        @Schema(description = "Nombre completo para mostrar en la interfaz.") String fullName,
        @Schema(description = "URL opcional de la fotografía.") String photoUrl,
        @Schema(description = "Código de la sede.") String campusCode,
        @Schema(description = "Código de la carrera.") String careerCode,
        @Schema(description = "Código del área.") String areaCode,
        @Schema(description = "Tipo institucional del participante.") String userType
) {
}
