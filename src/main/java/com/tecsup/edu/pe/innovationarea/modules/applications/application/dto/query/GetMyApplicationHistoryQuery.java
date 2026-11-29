package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query;

import java.util.UUID;

public record GetMyApplicationHistoryQuery(
        UUID applicantUserId,
        String status,
        int page,
        int size
) {
}
