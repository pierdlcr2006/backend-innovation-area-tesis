package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String name,
        String description,
        String executiveSummary,
        UUID innovationLineId,
        String status,
        String visibility,
        String campusCode,
        String careerCode,
        LocalDate startDate,
        LocalDate endDate,
        int version,
        Set<String> tags,
        boolean deleted,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt,
        List<ProjectMemberResponse> members,
        List<ProjectStageResponse> stages,
        List<ProjectDocumentResponse> documents,
        List<ProjectEvaluationResponse> evaluations,
        List<ProjectCommentResponse> comments,
        List<ProjectTimelineEventResponse> timeline,
        List<ProjectKpiResponse> kpis
) {
}
