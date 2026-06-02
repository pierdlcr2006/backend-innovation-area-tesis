package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateInnovationEventUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListInnovationEventsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateInnovationEventRequest;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/events")
@Tag(name = "Innovation Events", description = "Institutional events such as Pitch Competition and Innovation Challenge.")
public class InnovationEventController {

    private final ListInnovationEventsUseCase listInnovationEventsUseCase;
    private final CreateInnovationEventUseCase createInnovationEventUseCase;

    public InnovationEventController(ListInnovationEventsUseCase listInnovationEventsUseCase,
                                     CreateInnovationEventUseCase createInnovationEventUseCase) {
        this.listInnovationEventsUseCase = listInnovationEventsUseCase;
        this.createInnovationEventUseCase = createInnovationEventUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EVENT_READ')")
    @Operation(summary = "List innovation events")
    public ResponseEntity<ApiResponse<List<InnovationEventResponse>>> list() {
        var result = listInnovationEventsUseCase.list().stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(summary = "Create innovation event")
    public ResponseEntity<ApiResponse<InnovationEventResponse>> create(@Valid @RequestBody CreateInnovationEventRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createInnovationEventUseCase.create(EventRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
