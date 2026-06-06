package com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject;

public record Dni(String value) {

    public Dni {
        if (value != null) {
            value = value.trim();
            if (value.isBlank()) {
                value = null;
            } else if (!value.matches("^[0-9]{8}$")) {
                throw new IllegalArgumentException("Invalid DNI");
            }
        }
    }
}
