package com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject;

public record ProjectVersion(int value) {

    public ProjectVersion {
        if (value < 1) {
            throw new IllegalArgumentException("Project version must be greater than zero");
        }
    }

    public static ProjectVersion initial() {
        return new ProjectVersion(1);
    }

    public ProjectVersion next() {
        return new ProjectVersion(value + 1);
    }
}
