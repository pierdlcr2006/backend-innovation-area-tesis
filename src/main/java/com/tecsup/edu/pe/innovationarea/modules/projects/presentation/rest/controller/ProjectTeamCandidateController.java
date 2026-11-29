package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectTeamCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectTeamCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectTeamCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/team-candidates")
@Tag(name = "Project Team Candidates", description = "Available teams that can be assigned to an innovation project.")
public class ProjectTeamCandidateController {

    private final SearchProjectTeamCandidatesUseCase searchProjectTeamCandidatesUseCase;

    public ProjectTeamCandidateController(SearchProjectTeamCandidatesUseCase searchProjectTeamCandidatesUseCase) {
        this.searchProjectTeamCandidatesUseCase = searchProjectTeamCandidatesUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Search teams available to assign to project")
    public ResponseEntity<ApiResponse<PageResponse<ProjectTeamCandidateResponse>>> search(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        var result = searchProjectTeamCandidatesUseCase.search(new SearchProjectTeamCandidatesQuery(projectId, search, campusCode, tag, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toTeamCandidateResponse(result)));
    }
}
