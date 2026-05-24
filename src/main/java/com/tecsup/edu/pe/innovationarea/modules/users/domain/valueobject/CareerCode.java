package com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject;

public record CareerCode(String value) {

    public CareerCode {
        value = normalize(value);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }
}
