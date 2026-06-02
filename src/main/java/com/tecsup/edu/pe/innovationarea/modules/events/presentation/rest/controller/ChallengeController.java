package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeChallengeStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListChallengesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeChallengeStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateChallengeRequest;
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
@Tag(name = "Event Challenges", description = "Challenge statements for Innovation Challenge editions.")
public class ChallengeController {

    private final ListChallengesUseCase listChallengesUseCase;
    private final CreateChallengeUseCase createChallengeUseCase;
    private final ChangeChallengeStatusUseCase changeChallengeStatusUseCase;

    public ChallengeController(ListChallengesUseCase listChallengesUseCase, CreateChallengeUseCase createChallengeUseCase,
                               ChangeChallengeStatusUseCase changeChallengeStatusUseCase) {
        this.listChallengesUseCase = listChallengesUseCase;
        this.createChallengeUseCase = createChallengeUseCase;
        this.changeChallengeStatusUseCase = changeChallengeStatusUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CHALLENGE_READ')")
    @Operation(summary = "List challenges for an event edition")
    public ResponseEntity<ApiResponse<List<ChallengeResponse>>> list(@PathVariable UUID editionId) {
        var result = listChallengesUseCase.listByEdition(editionId).stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CHALLENGE_MANAGE')")
    @Operation(summary = "Create event challenge")
    public ResponseEntity<ApiResponse<ChallengeResponse>> create(@PathVariable UUID editionId,
                                                                 @Valid @RequestBody CreateChallengeRequest request,
                                                                 @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createChallengeUseCase.create(EventRestMapper.toCommand(editionId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PatchMapping("/{challengeId}/status")
    @PreAuthorize("hasAuthority('CHALLENGE_MANAGE')")
    @Operation(summary = "Change challenge lifecycle status")
    public ResponseEntity<ApiResponse<ChallengeResponse>> changeStatus(@PathVariable UUID editionId,
                                                                       @PathVariable UUID challengeId,
                                                                       @Valid @RequestBody ChangeChallengeStatusRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeChallengeStatusUseCase.change(EventRestMapper.toCommand(editionId, challengeId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
