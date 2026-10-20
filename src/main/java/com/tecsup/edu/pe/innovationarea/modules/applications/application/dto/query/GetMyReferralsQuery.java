package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query;

import java.util.UUID;

public record GetMyReferralsQuery(UUID teacherUserId, String status, int page, int size) {
}
