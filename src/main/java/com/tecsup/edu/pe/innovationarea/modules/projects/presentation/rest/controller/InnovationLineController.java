package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateInnovationLineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ListInnovationLinesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UpdateInnovationLineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateInnovationLineRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateInnovationLineRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.InnovationLineResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/v1/projects/innovation-lines")
@Tag(name = "Lineas de innovacion", description = "Catalogo institucional de lineas de innovacion para proyectos y postulaciones.")
public class InnovationLineController {

    private final ListInnovationLinesUseCase listInnovationLinesUseCase;
    private final CreateInnovationLineUseCase createInnovationLineUseCase;
    private final UpdateInnovationLineUseCase updateInnovationLineUseCase;

    public InnovationLineController(ListInnovationLinesUseCase listInnovationLinesUseCase,
                                    CreateInnovationLineUseCase createInnovationLineUseCase,
                                    UpdateInnovationLineUseCase updateInnovationLineUseCase) {
        this.listInnovationLinesUseCase = listInnovationLinesUseCase;
        this.createInnovationLineUseCase = createInnovationLineUseCase;
        this.updateInnovationLineUseCase = updateInnovationLineUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Listar lineas de innovacion activas",
            description = "Devuelve las lineas disponibles para nuevas postulaciones, ordenadas alfabeticamente. Incluye codigo estable y fechas de creacion y actualizacion.")
    public ResponseEntity<ApiResponse<List<InnovationLineResponse>>> listActive() {
        var result = listInnovationLinesUseCase.listActive().stream()
                .map(ProjectRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_CATALOG_MANAGE')")
    @Operation(summary = "Crear linea de innovacion",
            description = "Registra una linea activa con codigo institucional unico. El codigo no puede cambiarse despues porque otras entidades pueden referenciarlo.")
    public ResponseEntity<ApiResponse<InnovationLineResponse>> create(@Valid @RequestBody CreateInnovationLineRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createInnovationLineUseCase.create(ProjectRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PutMapping("/{lineId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_CATALOG_MANAGE')")
    @Operation(summary = "Modificar linea de innovacion",
            description = "Actualiza nombre, descripcion y disponibilidad de una linea existente sin alterar su codigo ni las referencias historicas. Una linea inactiva deja de figurar en el listado de lineas disponibles.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Linea actualizada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de linea invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Permiso de catalogo insuficiente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Linea no encontrada")
    })
    public ResponseEntity<ApiResponse<InnovationLineResponse>> update(@PathVariable UUID lineId,
                                                                       @Valid @RequestBody UpdateInnovationLineRequest request,
                                                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateInnovationLineUseCase.update(ProjectRestMapper.toCommand(lineId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
