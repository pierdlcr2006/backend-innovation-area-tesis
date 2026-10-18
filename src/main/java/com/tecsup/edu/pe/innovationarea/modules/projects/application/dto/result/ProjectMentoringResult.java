package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectMentoringResult(
        UUID projectId,
        String projectName,
        String status,
        List<ProjectMemberResult> mentors,
        List<ProjectStageResult> stages,
        List<ProjectCommentResult> feedback,
        Instant updatedAt
) {
}
