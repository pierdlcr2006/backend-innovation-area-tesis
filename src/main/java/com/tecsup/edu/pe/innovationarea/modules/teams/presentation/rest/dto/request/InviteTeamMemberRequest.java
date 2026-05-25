package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record InviteTeamMemberRequest(
        @NotNull
        UUID invitedUserId,

        @Pattern(regexp = "OWNER|CO_OWNER|MEMBER|MENTOR|REVIEWER|OBSERVER")
        String role,

        @Size(max = 700)
        String message,

        @Min(1)
        @Max(30)
        Integer expiresInDays
) {
}
