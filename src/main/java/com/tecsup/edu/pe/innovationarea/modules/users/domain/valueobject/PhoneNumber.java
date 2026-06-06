package com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject;

public record PhoneNumber(String value) {

    public PhoneNumber {
        if (value != null) {
            value = value.trim();
            if (value.isBlank()) {
                value = null;
            } else if (!value.matches("^[0-9]{9}$")) {
                throw new IllegalArgumentException("Invalid phone number");
            }
        }
    }
}
