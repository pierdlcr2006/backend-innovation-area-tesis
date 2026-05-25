package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangeTeamMemberRoleRequest(
        @NotBlank
        @Pattern(regexp = "OWNER|CO_OWNER|MEMBER|MENTOR|REVIEWER|OBSERVER")
        String role
) {
}
