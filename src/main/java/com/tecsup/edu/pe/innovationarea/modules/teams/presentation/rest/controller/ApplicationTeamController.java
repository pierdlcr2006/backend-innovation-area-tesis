package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamFromApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.ApplicationTeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/applications")
@Tag(name = "Equipos de postulacion", description = "Creacion de equipos vinculados a propuestas con invitaciones a integrantes")
public class ApplicationTeamController {

    private final CreateTeamFromApplicationUseCase createTeamFromApplication;

    public ApplicationTeamController(CreateTeamFromApplicationUseCase createTeamFromApplication) {
        this.createTeamFromApplication = createTeamFromApplication;
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/team")
    @PreAuthorize("hasAuthority('TEAM_CREATE') and hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Crear equipo desde mi postulacion",
            description = "Crea un único equipo para una postulación enviada o en evaluación, con el título de la propuesta en la descripción. El postulante es propietario; los demás integrantes reciben invitaciones de 14 días y solo se incorporan al aceptar. Repetir la solicitud devuelve el mismo equipo.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Equipo creado o recuperado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Estado no apto para crear equipo"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "El usuario no es el postulante"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Postulacion no encontrada")
    })
    public ResponseEntity<ApiResponse<ApplicationTeamResponse>> create(@PathVariable UUID applicationId,
                                                                         @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createTeamFromApplication.create(applicationId, actor.id());
        return ResponseEntity.ok(ApiResponse.ok(new ApplicationTeamResponse(result.applicationId(),
                TeamRestMapper.toResponse(result.team(), actor.id()))));
    }
}
