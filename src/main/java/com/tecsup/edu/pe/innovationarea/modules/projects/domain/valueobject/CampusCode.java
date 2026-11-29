package com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject;

import java.util.Locale;

public record CampusCode(String value) {

    public CampusCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Campus code is required");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
    }
}
