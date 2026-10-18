package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Equipo asociado a una postulacion; los integrantes invitados aun deben aceptar")
public record ApplicationTeamResponse(UUID applicationId, TeamResponse team) {
}
