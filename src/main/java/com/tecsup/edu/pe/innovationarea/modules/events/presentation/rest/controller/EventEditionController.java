package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeEventEditionStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateEventEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListEventEditionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeEventEditionStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateEventEditionRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventEditionResponse;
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
@RequestMapping("/v1/events/{eventId}/editions")
@Tag(name = "Event Editions", description = "Semiannual institutional event editions.")
public class EventEditionController {

    private final ListEventEditionsUseCase listEventEditionsUseCase;
    private final CreateEventEditionUseCase createEventEditionUseCase;
    private final ChangeEventEditionStatusUseCase changeEventEditionStatusUseCase;

    public EventEditionController(ListEventEditionsUseCase listEventEditionsUseCase,
                                  CreateEventEditionUseCase createEventEditionUseCase,
                                  ChangeEventEditionStatusUseCase changeEventEditionStatusUseCase) {
        this.listEventEditionsUseCase = listEventEditionsUseCase;
        this.createEventEditionUseCase = createEventEditionUseCase;
        this.changeEventEditionStatusUseCase = changeEventEditionStatusUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EVENT_READ')")
    @Operation(summary = "List event editions")
    public ResponseEntity<ApiResponse<List<EventEditionResponse>>> list(@PathVariable UUID eventId) {
        var result = listEventEditionsUseCase.listByEvent(eventId).stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(summary = "Create event edition")
    public ResponseEntity<ApiResponse<EventEditionResponse>> create(@PathVariable UUID eventId,
                                                                    @Valid @RequestBody CreateEventEditionRequest request,
                                                                    @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createEventEditionUseCase.create(EventRestMapper.toCommand(eventId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PatchMapping("/{editionId}/status")
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(summary = "Change event edition lifecycle status")
    public ResponseEntity<ApiResponse<EventEditionResponse>> changeStatus(@PathVariable UUID eventId,
                                                                          @PathVariable UUID editionId,
                                                                          @Valid @RequestBody ChangeEventEditionStatusRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeEventEditionStatusUseCase.change(EventRestMapper.toCommand(eventId, editionId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
