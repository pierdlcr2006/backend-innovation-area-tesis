package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Set;

public record UserProfileResponse(
        @Schema(description = "Identificador único del participante.", example = "550e8400-e29b-41d4-a716-446655440000")
        String id,
        @Schema(description = "Nombres.", example = "Piero")
        String firstName,
        @Schema(description = "Apellidos.", example = "De la Cruz")
        String lastName,
        @Schema(description = "Nombre completo calculado.", example = "Piero De la Cruz")
        String fullName,
        @Schema(description = "Correo institucional. No puede modificarse desde el perfil.", example = "piero@tecsup.edu.pe")
        String institutionalEmail,
        @Schema(description = "Correo personal opcional.", example = "piero.personal@gmail.com", nullable = true)
        String personalEmail,
        @Schema(description = "DNI institucional. No puede modificarse desde el perfil.", example = "12345678", nullable = true)
        String dni,
        @Schema(description = "Número celular opcional.", example = "987654321", nullable = true)
        String phone,
        @Schema(description = "URL de la fotografía de perfil.", example = "https://cdn.tecsup.edu.pe/perfiles/piero.jpg", nullable = true)
        String photoUrl,
        @Schema(description = "Código de sede institucional.", example = "LIMA", nullable = true)
        String campusCode,
        @Schema(description = "Código de carrera institucional.", example = "SOFTWARE", nullable = true)
        String careerCode,
        @Schema(description = "Código de área institucional.", example = "INNOVATION", nullable = true)
        String areaCode,
        @Schema(description = "Tipo institucional del usuario.", example = "STUDENT")
        String userType,
        @Schema(description = "Estado de la cuenta.", example = "ACTIVE")
        String status,
        @Schema(description = "Proveedor de autenticación.", example = "GOOGLE")
        String provider,
        @Schema(description = "Roles activos asignados al participante.")
        Set<RoleSummaryResponse> roles,
        @Schema(description = "Permisos efectivos de la cuenta del participante.", example = "[\"APPLICATION_CREATE\", \"APPLICATION_READ_OWN\"]")
        Set<String> permissions,
        @Schema(description = "Fecha de creación de la cuenta.", example = "2026-01-15T14:30:00Z")
        Instant createdAt,
        @Schema(description = "Fecha de la última actualización del perfil.", example = "2026-09-26T23:45:00Z")
        Instant updatedAt,
        @Schema(description = "Fecha del último acceso, si existe.", example = "2026-09-26T22:10:00Z", nullable = true)
        Instant lastLoginAt
) {
}
