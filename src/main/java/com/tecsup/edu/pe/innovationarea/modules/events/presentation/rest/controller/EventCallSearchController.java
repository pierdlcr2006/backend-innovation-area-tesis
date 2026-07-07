package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchCallsForApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchCallsForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.CallForApplicationsSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.mapper.EventRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/v1/event-calls")
@Tag(name = "Convocatorias De Eventos", description = "Busqueda global de convocatorias institucionales.")
public class EventCallSearchController {

    private final SearchCallsForApplicationsUseCase searchCallsForApplicationsUseCase;

    public EventCallSearchController(SearchCallsForApplicationsUseCase searchCallsForApplicationsUseCase) {
        this.searchCallsForApplicationsUseCase = searchCallsForApplicationsUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CALL_READ')")
    @Operation(
            summary = "Buscar convocatorias de eventos",
            description = "Lista global paginada de convocatorias. Devuelve datos de la convocatoria, su edicion padre y el evento padre. Estados CallStatus: DRAFT, OPEN, CLOSED, ARCHIVED. Periodos EventPeriod: MID_YEAR, END_YEAR."
    )
    public ResponseEntity<ApiResponse<PageResponse<CallForApplicationsSummaryResponse>>> search(
            @RequestParam(required = false) UUID eventId,
            @RequestParam(required = false) UUID editionId,
            @Parameter(description = "Tipo de evento.", example = "PITCH_COMPETITION", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"}))
            @RequestParam(required = false) String eventType,
            @Parameter(description = "Estado de la convocatoria.", example = "OPEN", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}))
            @RequestParam(required = false) String status,
            @Parameter(description = "Periodo institucional de la edicion.", example = "MID_YEAR", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"MID_YEAR", "END_YEAR"}))
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Integer year,
            @Parameter(description = "Si es true, solo muestra convocatorias visibles: evento activo, edicion OPEN, convocatoria OPEN y fecha vigente.")
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @Parameter(description = "Si es false, excluye convocatorias vencidas.")
            @RequestParam(defaultValue = "true") boolean includePast,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam(required = false) LocalDate fromDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo y direccion de ordenamiento. Campos: startDate, endDate, status, title, year, period, eventName, eventType, createdAt, updatedAt.", example = "startDate,desc")
            @RequestParam(defaultValue = "startDate,desc") String sort
    ) {
        var result = searchCallsForApplicationsUseCase.search(new SearchCallsForApplicationsQuery(
                eventId,
                editionId,
                eventType,
                status,
                period,
                year,
                activeOnly,
                includePast,
                fromDate,
                toDate,
                search,
                page,
                size,
                sort
        ));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toCallSummaryResponse(result)));
    }
}
