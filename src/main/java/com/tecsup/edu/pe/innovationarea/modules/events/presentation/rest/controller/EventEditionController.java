package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeEventEditionStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateEventEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListEventEditionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateEventEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeEventEditionStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateEventEditionRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateEventEditionRequest;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventCoverStore;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/events/{eventId}/editions")
@Tag(name = "Ediciones De Eventos", description = "Ediciones semestrales de eventos institucionales. MID_YEAR corresponde a enero-junio y END_YEAR a julio-diciembre.")
public class EventEditionController {

    private final ListEventEditionsUseCase listEventEditionsUseCase;
    private final CreateEventEditionUseCase createEventEditionUseCase;
    private final UpdateEventEditionUseCase updateEventEditionUseCase;
    private final ChangeEventEditionStatusUseCase changeEventEditionStatusUseCase;

    private final EventCoverStore covers;

    public EventEditionController(EventCoverStore covers, ListEventEditionsUseCase listEventEditionsUseCase,
                                  CreateEventEditionUseCase createEventEditionUseCase,
                                  UpdateEventEditionUseCase updateEventEditionUseCase,
                                  ChangeEventEditionStatusUseCase changeEventEditionStatusUseCase) {
        this.covers = covers;
        this.listEventEditionsUseCase = listEventEditionsUseCase;
        this.createEventEditionUseCase = createEventEditionUseCase;
        this.updateEventEditionUseCase = updateEventEditionUseCase;
        this.changeEventEditionStatusUseCase = changeEventEditionStatusUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EVENT_READ')")
    @Operation(summary = "Listar ediciones de un evento")
    public ResponseEntity<ApiResponse<List<EventEditionResponse>>> list(@PathVariable UUID eventId) {
        var result = listEventEditionsUseCase.listByEvent(eventId).stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(
            summary = "Crear edicion de evento",
            description = "Crea una edicion en estado DRAFT. El periodo MID_YEAR solo acepta fechas de enero a junio del ano declarado; END_YEAR solo acepta fechas de julio a diciembre del ano declarado."
    )
    public ResponseEntity<ApiResponse<EventEditionResponse>> create(@PathVariable UUID eventId,
                                                                    @Valid @RequestBody CreateEventEditionRequest request,
                                                                    @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createEventEditionUseCase.create(EventRestMapper.toCommand(eventId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PutMapping(value = "/{editionId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(
            summary = "Editar edicion de evento",
            description = """
                    Actualiza nombre, ano, periodo y fechas de una edicion.
                    Reglas:
                    - Solo se permite editar si la edicion esta en estado DRAFT.
                    - No cambia el estado de la edicion; los cambios de estado se realizan con PATCH /status.
                    - No puede existir otra edicion del mismo evento con el mismo ano y periodo.
                    - period solo acepta MID_YEAR o END_YEAR.
                    - MID_YEAR solo permite fechas entre enero y junio del ano declarado.
                    - END_YEAR solo permite fechas entre julio y diciembre del ano declarado.
                    """
    )
    public ResponseEntity<ApiResponse<EventEditionResponse>> update(@PathVariable UUID eventId,
                                                                    @PathVariable UUID editionId,
                                                                    @Valid @RequestBody UpdateEventEditionRequest request,
                                                                    @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateEventEditionUseCase.update(EventRestMapper.toCommand(eventId, editionId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Transactional
    @Operation(summary = "Crear con portada JPEG", description = "Partes data (JSON) y cover (JPEG de hasta 2 MB).")
    public ResponseEntity<ApiResponse<EventEditionResponse>> createWithCover(@PathVariable UUID eventId,
            @Valid @RequestPart("data") CreateEventEditionRequest request, @RequestPart("cover") MultipartFile cover,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = EventCoverController.validate(cover);
        var response = create(eventId, request, actor);
        covers.save(EventCoverStore.Owner.EDITION, response.getBody().data().id(), jpeg);
        return response;
    }

    @PutMapping(value = "/{editionId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Transactional
    @Operation(summary = "Editar con portada JPEG", description = "Partes data (JSON) y cover (JPEG de hasta 2 MB).")
    public ResponseEntity<ApiResponse<EventEditionResponse>> updateWithCover(@PathVariable UUID eventId,
            @PathVariable UUID editionId, @Valid @RequestPart("data") UpdateEventEditionRequest request,
            @RequestPart("cover") MultipartFile cover, @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = EventCoverController.validate(cover);
        var response = update(eventId, editionId, request, actor);
        covers.save(EventCoverStore.Owner.EDITION, editionId, jpeg);
        return response;
    }

    @PatchMapping("/{editionId}/status")
    @PreAuthorize("hasAuthority('EVENT_MANAGE')")
    @Operation(summary = "Cambiar estado de la edicion")
    public ResponseEntity<ApiResponse<EventEditionResponse>> changeStatus(@PathVariable UUID eventId,
                                                                          @PathVariable UUID editionId,
                                                                          @Valid @RequestBody ChangeEventEditionStatusRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeEventEditionStatusUseCase.change(EventRestMapper.toCommand(eventId, editionId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
