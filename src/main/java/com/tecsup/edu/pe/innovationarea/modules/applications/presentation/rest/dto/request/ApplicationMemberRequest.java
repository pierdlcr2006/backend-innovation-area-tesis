package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ApplicationMemberRequest(
        @NotNull
        @Schema(description = "Registered system user id. Personal data such as DNI, phone, names and emails are read from User Management.")
        UUID userId
) {
}
