package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamActivityUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamParticipationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/teams/{teamId:[0-9a-fA-F\\-]{36}}/activity")
@Tag(name = "Team Activity", description = "Team collaboration activity and future audit timeline.")
public class TeamActivityController {

    private final ListTeamActivityUseCase listTeamActivityUseCase;

    public TeamActivityController(ListTeamActivityUseCase listTeamActivityUseCase) {
        this.listTeamActivityUseCase = listTeamActivityUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('TEAM_READ','TEAM_ACTIVITY_READ')")
    @Operation(summary = "List team activity")
    public ResponseEntity<ApiResponse<List<TeamParticipationResponse>>> activity(@PathVariable UUID teamId) {
        var result = listTeamActivityUseCase.listActivity(teamId).stream()
                .map(TeamRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
