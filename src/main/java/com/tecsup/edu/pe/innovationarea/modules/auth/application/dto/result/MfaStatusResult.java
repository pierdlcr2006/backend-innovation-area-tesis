package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

import java.time.Instant;

public record MfaStatusResult(boolean enabled, String method, Instant verifiedAt, boolean required) {
}
