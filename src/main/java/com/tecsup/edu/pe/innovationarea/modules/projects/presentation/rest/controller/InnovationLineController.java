package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ListInnovationLinesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.InnovationLineResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/projects/innovation-lines")
@Tag(name = "Innovation Lines", description = "Institutional innovation lines catalog.")
public class InnovationLineController {

    private final ListInnovationLinesUseCase listInnovationLinesUseCase;

    public InnovationLineController(ListInnovationLinesUseCase listInnovationLinesUseCase) {
        this.listInnovationLinesUseCase = listInnovationLinesUseCase;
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
}
