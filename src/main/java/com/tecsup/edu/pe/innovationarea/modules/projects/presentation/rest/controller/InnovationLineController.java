package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateInnovationLineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ListInnovationLinesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateInnovationLineRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.InnovationLineResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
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
@RequestMapping("/v1/projects/innovation-lines")
@Tag(name = "Innovation Lines", description = "Institutional innovation lines catalog.")
public class InnovationLineController {

    private final ListInnovationLinesUseCase listInnovationLinesUseCase;
    private final CreateInnovationLineUseCase createInnovationLineUseCase;

    public InnovationLineController(ListInnovationLinesUseCase listInnovationLinesUseCase, CreateInnovationLineUseCase createInnovationLineUseCase) {
        this.listInnovationLinesUseCase = listInnovationLinesUseCase;
        this.createInnovationLineUseCase = createInnovationLineUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "List active innovation lines")
    public ResponseEntity<ApiResponse<List<InnovationLineResponse>>> listActive() {
        var result = listInnovationLinesUseCase.listActive().stream()
                .map(ProjectRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_CATALOG_MANAGE')")
    @Operation(summary = "Create innovation line")
    public ResponseEntity<ApiResponse<InnovationLineResponse>> create(@Valid @RequestBody CreateInnovationLineRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createInnovationLineUseCase.create(ProjectRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
