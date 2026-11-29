package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchChallengesQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.SearchChallengesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response.ChallengeSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.mapper.EventRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/event-challenges")
@Tag(name = "Retos De Eventos", description = "Busqueda global de retos de Innovation Challenge.")
public class EventChallengeSearchController {

    private final SearchChallengesUseCase searchChallengesUseCase;

    public EventChallengeSearchController(SearchChallengesUseCase searchChallengesUseCase) {
        this.searchChallengesUseCase = searchChallengesUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CHALLENGE_READ')")
    @Operation(
            summary = "Buscar retos de eventos",
            description = "Lista global paginada de retos de Innovation Challenge. Devuelve datos del reto, su edicion padre y el evento padre. Estados ChallengeStatus: DRAFT, OPEN, CLOSED, ARCHIVED. Periodos EventPeriod: MID_YEAR, END_YEAR."
    )
    public ResponseEntity<ApiResponse<PageResponse<ChallengeSummaryResponse>>> search(
            @RequestParam(required = false) UUID eventId,
            @RequestParam(required = false) UUID editionId,
            @Parameter(description = "Estado del reto.", example = "OPEN", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}))
            @RequestParam(required = false) String status,
            @Parameter(description = "Periodo institucional de la edicion.", example = "MID_YEAR", schema = @io.swagger.v3.oas.annotations.media.Schema(allowableValues = {"MID_YEAR", "END_YEAR"}))
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String innovationLineCode,
            @Parameter(description = "Si es true, solo muestra retos visibles: evento activo, edicion OPEN y reto OPEN.")
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @Parameter(description = "Si es false, excluye retos cuya edicion ya finalizo.")
            @RequestParam(defaultValue = "true") boolean includePast,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo y direccion de ordenamiento. Campos: title, status, year, period, eventName, createdAt, updatedAt.", example = "createdAt,desc")
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        var result = searchChallengesUseCase.search(new SearchChallengesQuery(
                eventId,
                editionId,
                status,
                period,
                year,
                innovationLineCode,
                activeOnly,
                includePast,
                search,
                page,
                size,
                sort
        ));
        return ResponseEntity.ok(ApiResponse.ok(EventRestMapper.toChallengeSummaryResponse(result)));
    }
}
