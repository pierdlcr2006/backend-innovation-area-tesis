package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchEventEditionsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchEventEditionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.EventEditionSummaryResponse;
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
@RequestMapping("/v1/event-editions")
@Tag(name = "Ediciones De Eventos", description = "Ediciones semestrales de eventos institucionales. MID_YEAR corresponde a enero-junio y END_YEAR a julio-diciembre.")
public class EventEditionSearchController {

    private final SearchEventEditionsUseCase searchEventEditionsUseCase;

    public EventEditionSearchController(SearchEventEditionsUseCase searchEventEditionsUseCase) {
        this.searchEventEditionsUseCase = searchEventEditionsUseCase;
    }

    @GetMapping("/public")
    @PreAuthorize("isAuthenticated() and (hasAuthority('EVENT_CATALOG_READ') or !hasAnyRole('GUEST', 'APPLICANT') or hasAnyRole('ADMIN', 'INNOVATION_ADMIN', 'STUDENT', 'TEACHER'))")
    @Operation(summary = "Listar ediciones publicas visibles para participantes")
    public ResponseEntity<ApiResponse<PageResponse<EventEditionSummaryResponse>>> publicEditions(
            @Parameter(description = "Tipo de evento.", example = "PITCH_COMPETITION", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"}))
            @RequestParam(required = false) String eventType,
            @Parameter(description = "Periodo de la edicion.", example = "MID_YEAR", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"MID_YEAR", "END_YEAR"}))
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,asc") String sort
    ) {
        var result = searchEventEditionsUseCase.search(new SearchEventEditionsQuery(
                null,
                eventType,
                null,
                period,
                year,
                true,
                false,
                null,
                null,
                search,
                page,
                size,
                sort
        ));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toEditionSummaryResponse(result)));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EVENT_READ')")
    @Operation(summary = "Buscar ediciones de eventos con detalle del evento padre")
    public ResponseEntity<ApiResponse<PageResponse<EventEditionSummaryResponse>>> search(
            @RequestParam(required = false) UUID eventId,
            @Parameter(description = "Tipo de evento.", example = "INNOVATION_CHALLENGE", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"}))
            @RequestParam(required = false) String eventType,
            @Parameter(description = "Estado de la edicion.", example = "OPEN", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}))
            @RequestParam(required = false) String status,
            @Parameter(description = "Periodo de la edicion.", example = "MID_YEAR", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"MID_YEAR", "END_YEAR"}))
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "false") boolean includePast,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam(required = false) LocalDate fromDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String sort
    ) {
        var result = searchEventEditionsUseCase.search(new SearchEventEditionsQuery(
                eventId,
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
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toEditionSummaryResponse(result)));
    }
}
