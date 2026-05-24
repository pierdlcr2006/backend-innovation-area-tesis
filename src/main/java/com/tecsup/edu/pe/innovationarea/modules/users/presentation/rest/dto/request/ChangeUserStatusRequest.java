package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangeUserStatusRequest(
        @NotBlank
        @Pattern(regexp = "ACTIVE|INACTIVE|DISABLED|PENDING")
        String status
) {
}
