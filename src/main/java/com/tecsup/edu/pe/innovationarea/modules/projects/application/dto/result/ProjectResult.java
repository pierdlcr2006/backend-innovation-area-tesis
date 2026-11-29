package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ProjectResult(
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
        List<ProjectMemberResult> members,
        List<ProjectStageResult> stages,
        List<ProjectDocumentResult> documents,
        List<ProjectEvaluationResult> evaluations,
        List<ProjectCommentResult> comments,
        List<ProjectTimelineEventResult> timeline,
        List<ProjectKpiResult> kpis
) {
}
