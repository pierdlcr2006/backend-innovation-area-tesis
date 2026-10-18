package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Invitacion a un usuario registrado; no crea membresia hasta la aceptacion")
public record InviteTeamMemberRequest(
        @Schema(description = "Identificador del usuario invitado")
        @NotNull
        UUID invitedUserId,

        @Schema(description = "Rol propuesto; por defecto MEMBER", example = "MEMBER")
        @Pattern(regexp = "OWNER|CO_OWNER|MEMBER|MENTOR|REVIEWER|OBSERVER")
        String role,

        @Schema(description = "Mensaje opcional para el invitado")
        @Size(max = 700)
        String message,

        @Schema(description = "Dias hasta el vencimiento, entre 1 y 30", example = "14")
        @Min(1)
        @Max(30)
        Integer expiresInDays
) {
}
