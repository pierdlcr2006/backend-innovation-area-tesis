package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Alerta priorizada de un proyecto en mentoría activa")
public record MentorAlertResponse(UUID projectId, String projectName, String type, String severity,
                                  int days, String message) {
    public static MentorAlertResponse from(MentorAlertResult result) {
        return new MentorAlertResponse(result.projectId(), result.projectName(), result.type().name(),
                result.severity().name(), result.days(), result.message());
    }
}
