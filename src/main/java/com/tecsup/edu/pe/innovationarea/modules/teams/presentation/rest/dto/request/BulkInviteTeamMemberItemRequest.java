package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record BulkInviteTeamMemberItemRequest(
        @NotNull
        UUID userId,

        @Pattern(regexp = "OWNER|CO_OWNER|MEMBER|MENTOR|REVIEWER|OBSERVER")
        String role
) {
}
