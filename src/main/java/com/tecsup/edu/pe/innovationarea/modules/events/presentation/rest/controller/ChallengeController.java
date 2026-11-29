package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeChallengeStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListChallengesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeChallengeStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateChallengeRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateChallengeRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.ChallengeResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.mapper.EventRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/event-editions/{editionId}/challenges")
@Tag(
        name = "Retos De Eventos",
        description = "Retos definidos para ediciones de Innovation Challenge. Una edicion puede tener varios retos abiertos porque cada reto representa una problematica distinta."
)
public class ChallengeController {

    private final ListChallengesUseCase listChallengesUseCase;
    private final CreateChallengeUseCase createChallengeUseCase;
    private final ChangeChallengeStatusUseCase changeChallengeStatusUseCase;
    private final UpdateChallengeUseCase updateChallengeUseCase;

    public ChallengeController(ListChallengesUseCase listChallengesUseCase, CreateChallengeUseCase createChallengeUseCase,
                               ChangeChallengeStatusUseCase changeChallengeStatusUseCase,
                               UpdateChallengeUseCase updateChallengeUseCase) {
        this.listChallengesUseCase = listChallengesUseCase;
        this.createChallengeUseCase = createChallengeUseCase;
        this.changeChallengeStatusUseCase = changeChallengeStatusUseCase;
        this.updateChallengeUseCase = updateChallengeUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CHALLENGE_READ')")
    @Operation(summary = "Listar retos de una edicion")
    public ResponseEntity<ApiResponse<List<ChallengeResponse>>> list(@PathVariable UUID editionId) {
        var result = listChallengesUseCase.listByEdition(editionId).stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CHALLENGE_MANAGE')")
    @Operation(
            summary = "Crear reto de evento",
            description = "Crea un reto para una edicion de tipo INNOVATION_CHALLENGE. Estado inicial permitido: DRAFT. Para abrir, cerrar o archivar use PATCH /status."
    )
    public ResponseEntity<ApiResponse<ChallengeResponse>> create(@PathVariable UUID editionId,
                                                                 @Valid @RequestBody CreateChallengeRequest request,
                                                                 @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createChallengeUseCase.create(EventRestMapper.toCommand(editionId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PatchMapping("/{challengeId}")
    @PreAuthorize("hasAuthority('CHALLENGE_MANAGE')")
    @Operation(
            summary = "Editar reto de evento",
            description = "Edita el contenido de un reto sin cambiar su estado. Reglas: DRAFT permite editar todos los campos; OPEN sin postulaciones permite editar todos los campos; OPEN con postulaciones solo permite ajustes no estructurales en description, expectedOutcome y sponsor; CLOSED y ARCHIVED no son editables. Estados del enum ChallengeStatus: DRAFT, OPEN, CLOSED, ARCHIVED."
    )
    public ResponseEntity<ApiResponse<ChallengeResponse>> update(@PathVariable UUID editionId,
                                                                 @PathVariable UUID challengeId,
                                                                 @Valid @RequestBody UpdateChallengeRequest request,
                                                                 @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateChallengeUseCase.update(EventRestMapper.toCommand(editionId, challengeId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PatchMapping("/{challengeId}/status")
    @PreAuthorize("hasAuthority('CHALLENGE_MANAGE')")
    @Operation(
            summary = "Cambiar estado del reto",
            description = "Cambia el estado del reto. Estados permitidos del enum ChallengeStatus: DRAFT, OPEN, CLOSED y ARCHIVED. Transicion valida: DRAFT -> OPEN -> CLOSED -> ARCHIVED. Un reto solo puede abrirse cuando la edicion del evento esta OPEN."
    )
    public ResponseEntity<ApiResponse<ChallengeResponse>> changeStatus(@PathVariable UUID editionId,
                                                                       @PathVariable UUID challengeId,
                                                                       @Valid @RequestBody ChangeChallengeStatusRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeChallengeStatusUseCase.change(EventRestMapper.toCommand(editionId, challengeId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
