package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BulkInviteTeamMembersRequest(
        @NotEmpty
        @Size(max = 50)
        List<@Valid BulkInviteTeamMemberItemRequest> members,

        @Size(max = 700)
        String message,

        @Min(1)
        @Max(30)
        Integer expiresInDays,

        boolean sendEmail
) {
}
