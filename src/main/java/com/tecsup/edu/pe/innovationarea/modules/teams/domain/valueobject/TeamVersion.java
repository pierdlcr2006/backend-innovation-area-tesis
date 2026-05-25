package com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject;

public record TeamVersion(int value) {

    public TeamVersion {
        if (value < 1) {
            throw new IllegalArgumentException("Team version must be greater than zero");
        }
    }

    public static TeamVersion initial() {
        return new TeamVersion(1);
    }

    public TeamVersion next() {
        return new TeamVersion(value + 1);
    }
}
