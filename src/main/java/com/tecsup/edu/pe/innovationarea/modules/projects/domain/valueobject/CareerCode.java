package com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject;

import java.util.Locale;

public record CareerCode(String value) {

    public CareerCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Career code is required");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
    }
}
