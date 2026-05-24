package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectTimelineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectTimelineEventResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/timeline")
@Tag(name = "Project Timeline", description = "Project lifecycle, traceability and versioning events.")
public class ProjectTimelineController {

    private final GetProjectTimelineUseCase getProjectTimelineUseCase;

    public ProjectTimelineController(GetProjectTimelineUseCase getProjectTimelineUseCase) {
        this.getProjectTimelineUseCase = getProjectTimelineUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_READ','PROJECT_TIMELINE_READ')")
    @Operation(summary = "Get project timeline")
    public ResponseEntity<ApiResponse<List<ProjectTimelineEventResponse>>> timeline(@PathVariable UUID projectId) {
        var result = getProjectTimelineUseCase.getTimeline(projectId).stream()
                .map(ProjectRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
