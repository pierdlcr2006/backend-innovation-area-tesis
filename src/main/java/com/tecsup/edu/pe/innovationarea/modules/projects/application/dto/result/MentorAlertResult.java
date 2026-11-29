package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.util.UUID;

public record MentorAlertResult(UUID projectId, String projectName, Type type, Severity severity,
                                int days, String message) {
    public enum Type { OVERDUE_STAGE, NO_PROGRESS, NO_FEEDBACK }
    public enum Severity { HIGH, MEDIUM, LOW }
}
