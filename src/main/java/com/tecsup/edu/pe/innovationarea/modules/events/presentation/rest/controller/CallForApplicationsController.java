package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeCallStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateCallForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListCallsForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateCallForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.ChangeCallStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.CreateCallForApplicationsRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request.UpdateCallForApplicationsRequest;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.CallForApplicationsResponse;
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

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventCoverStore;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/event-editions/{editionId}/calls")
@Tag(
        name = "Convocatorias De Eventos",
        description = "Convocatorias de postulacion para eventos institucionales. Una edicion puede tener varias convocatorias secuenciales, pero solo una convocatoria OPEN a la vez."
)
public class CallForApplicationsController {

    private final ListCallsForApplicationsUseCase listCallsForApplicationsUseCase;
    private final CreateCallForApplicationsUseCase createCallForApplicationsUseCase;
    private final ChangeCallStatusUseCase changeCallStatusUseCase;
    private final UpdateCallForApplicationsUseCase updateCallForApplicationsUseCase;

    private final EventCoverStore covers;

    public CallForApplicationsController(EventCoverStore covers, ListCallsForApplicationsUseCase listCallsForApplicationsUseCase,
                                         CreateCallForApplicationsUseCase createCallForApplicationsUseCase,
                                         ChangeCallStatusUseCase changeCallStatusUseCase,
                                         UpdateCallForApplicationsUseCase updateCallForApplicationsUseCase) {
        this.covers = covers;
        this.listCallsForApplicationsUseCase = listCallsForApplicationsUseCase;
        this.createCallForApplicationsUseCase = createCallForApplicationsUseCase;
        this.changeCallStatusUseCase = changeCallStatusUseCase;
        this.updateCallForApplicationsUseCase = updateCallForApplicationsUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CALL_READ')")
    @Operation(summary = "Listar convocatorias de una edicion")
    public ResponseEntity<ApiResponse<List<CallForApplicationsResponse>>> list(@PathVariable UUID editionId) {
        var result = listCallsForApplicationsUseCase.listByEdition(editionId).stream()
                .map(EventRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('CALL_MANAGE')")
    @Operation(
            summary = "Crear convocatoria de postulacion",
            description = "Crea una nueva convocatoria para la edicion indicada. Se permiten varias convocatorias por edicion, por ejemplo regular, ampliada o extraordinaria. En creacion el estado permitido es DRAFT; para abrirla use PATCH /status."
    )
    public ResponseEntity<ApiResponse<CallForApplicationsResponse>> create(@PathVariable UUID editionId,
                                                                           @Valid @RequestBody CreateCallForApplicationsRequest request,
                                                                           @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createCallForApplicationsUseCase.create(EventRestMapper.toCommand(editionId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PatchMapping(value = "/{callId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('CALL_MANAGE')")
    @Operation(
            summary = "Editar convocatoria de postulacion",
            description = "Edita terminos y fechas de una convocatoria sin cambiar su estado. Reglas: DRAFT permite editar todos los campos; OPEN permite editar textos, extender endDate y aumentar maxTeamSize; CLOSED y ARCHIVED no son editables. Las fechas deben estar dentro de la edicion y no pueden solaparse con otra convocatoria."
    )
    public ResponseEntity<ApiResponse<CallForApplicationsResponse>> update(@PathVariable UUID editionId,
                                                                           @PathVariable UUID callId,
                                                                           @Valid @RequestBody UpdateCallForApplicationsRequest request,
                                                                           @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateCallForApplicationsUseCase.update(EventRestMapper.toCommand(editionId, callId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('CALL_MANAGE')")
    @Transactional
    @Operation(summary = "Crear con portada JPEG", description = "Partes data (JSON) y cover (JPEG de hasta 2 MB).")
    public ResponseEntity<ApiResponse<CallForApplicationsResponse>> createWithCover(@PathVariable UUID editionId,
            @Valid @RequestPart("data") CreateCallForApplicationsRequest request, @RequestPart("cover") MultipartFile cover,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = EventCoverController.validate(cover);
        var response = create(editionId, request, actor);
        covers.save(EventCoverStore.Owner.CALL, response.getBody().data().id(), jpeg);
        return response;
    }

    @PatchMapping(value = "/{callId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('CALL_MANAGE')")
    @Transactional
    @Operation(summary = "Editar con portada JPEG", description = "Partes data (JSON) y cover (JPEG de hasta 2 MB).")
    public ResponseEntity<ApiResponse<CallForApplicationsResponse>> updateWithCover(@PathVariable UUID editionId,
            @PathVariable UUID callId, @Valid @RequestPart("data") UpdateCallForApplicationsRequest request,
            @RequestPart("cover") MultipartFile cover, @AuthenticationPrincipal AuthenticatedUser actor) {
        byte[] jpeg = EventCoverController.validate(cover);
        var response = update(editionId, callId, request, actor);
        covers.save(EventCoverStore.Owner.CALL, callId, jpeg);
        return response;
    }

    @PatchMapping("/{callId}/status")
    @PreAuthorize("hasAuthority('CALL_MANAGE')")
    @Operation(
            summary = "Cambiar estado de la convocatoria",
            description = "Cambia el estado de una convocatoria. Estados permitidos: DRAFT, OPEN, CLOSED y ARCHIVED. Transicion valida: DRAFT -> OPEN -> CLOSED -> ARCHIVED. Solo puede existir una convocatoria OPEN por edicion."
    )
    public ResponseEntity<ApiResponse<CallForApplicationsResponse>> changeStatus(@PathVariable UUID editionId,
                                                                                 @PathVariable UUID callId,
                                                                                 @Valid @RequestBody ChangeCallStatusRequest request,
                                                                                 @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeCallStatusUseCase.change(EventRestMapper.toCommand(editionId, callId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toResponse(result)));
    }
}
