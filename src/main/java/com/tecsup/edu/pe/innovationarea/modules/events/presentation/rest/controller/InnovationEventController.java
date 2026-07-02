package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateInnovationEventUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListInnovationEventsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateInnovationEventUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateInnovationEventRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateInnovationEventRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.InnovationEventResponse;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/events")
@Tag(name = "Eventos De Innovacion", description = "Eventos institucionales como Pitch Competition e Innovation Challenge.")
public class InnovationEventController {

    private final ListInnovationEventsUseCase listInnovationEventsUseCase;
    private final CreateInnovationEventUseCase createInnovationEventUseCase;
    private final UpdateInnovationEventUseCase updateInnovationEventUseCase;

    public InnovationEventController(ListInnovationEventsUseCase listInnovationEventsUseCase,
                                     CreateInnovationEventUseCase createInnovationEventUseCase,
                                     UpdateInnovationEventUseCase updateInnovationEventUseCase) {
        this.listInnovationEventsUseCase = listInnovationEventsUseCase;
        this.createInnovationEventUseCase = createInnovationEventUseCase;
        this.updateInnovationEventUseCase = updateInnovationEventUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EVENT_READ')")
    @Operation(summary = "Listar eventos de innovacion")
    public ResponseEntity<ApiResponse<List<InnovationEventResponse>>> list() {
        var result = listInnovationEventsUseCase.list().stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(summary = "Crear evento de innovacion")
    public ResponseEntity<ApiResponse<InnovationEventResponse>> create(@Valid @RequestBody CreateInnovationEventRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createInnovationEventUseCase.create(EventRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PutMapping("/{eventId}")
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(
            summary = "Editar evento de innovacion",
            description = "Actualiza nombre, descripcion y estado activo del evento base. El tipo del evento no se edita porque define reglas de negocio como Pitch Competition o Innovation Challenge."
    )
    public ResponseEntity<ApiResponse<InnovationEventResponse>> update(@PathVariable UUID eventId,
                                                                       @Valid @RequestBody UpdateInnovationEventRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateInnovationEventUseCase.update(EventRestMapper.toCommand(eventId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
