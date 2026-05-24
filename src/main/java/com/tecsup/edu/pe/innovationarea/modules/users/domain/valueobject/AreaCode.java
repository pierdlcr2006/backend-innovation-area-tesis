package com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject;

public record AreaCode(String value) {

    public AreaCode {
        value = normalize(value);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }
}
