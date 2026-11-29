package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

public enum ApplicationStatus {
    DRAFT,
    SUBMITTED,
    UNDER_REVIEW,
    OBSERVED,
    PRE_SELECTED,
    ACCEPTED,
    REJECTED,
    WITHDRAWN,
    CONVERTED_TO_PROJECT;

    public String label() {
        return switch (this) {
            case DRAFT -> "Borrador";
            case SUBMITTED -> "Enviada";
            case UNDER_REVIEW -> "En revisión";
            case OBSERVED -> "Observada";
            case PRE_SELECTED -> "Preseleccionada";
            case ACCEPTED -> "Aceptada";
            case REJECTED -> "Rechazada";
            case WITHDRAWN -> "Retirada";
            case CONVERTED_TO_PROJECT -> "Convertida en proyecto";
        };
    }
}
