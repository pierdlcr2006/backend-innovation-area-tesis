package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank
        @Size(max = 90)
        String firstName,

        @NotBlank
        @Size(max = 90)
        String lastName,

        @NotBlank
        @Email
        @Size(max = 180)
        String institutionalEmail,

        @Email
        @Size(max = 180)
        String personalEmail,

        @Pattern(regexp = "^[0-9]{8}$")
        String dni,

        @Pattern(regexp = "^[0-9]{9}$")
        String phone,

        @Size(max = 500)
        String photoUrl,

        @Size(max = 40)
        String campusCode,

        @Size(max = 40)
        String careerCode,

        @Size(max = 40)
        String areaCode,

        @NotBlank
        @Pattern(regexp = "STUDENT|TEACHER|ADMIN|STAFF|COORDINATOR")
        String userType,

        @Pattern(regexp = "ACTIVE|INACTIVE|DISABLED|PENDING")
        String status,

        @Pattern(regexp = "LOCAL|GOOGLE")
        String provider
) {
}
