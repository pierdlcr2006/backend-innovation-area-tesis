package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query;

import java.time.LocalDate;
import java.util.UUID;

public record SearchProjectsQuery(
        String search,
        String status,
        String innovationLineCode,
        String campusCode,
        String careerCode,
        UUID ownerId,
        UUID memberId,
        UUID mentorId,
        String tag,
        LocalDate startFrom,
        LocalDate endTo,
        LocalDate availableOn,
        LocalDate createdFrom,
        LocalDate createdTo,
        int page,
        int size,
        String sort
) {
}
