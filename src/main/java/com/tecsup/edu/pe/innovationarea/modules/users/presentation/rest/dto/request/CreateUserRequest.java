package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear un usuario institucional o local. El backend define automaticamente el proveedor de autenticacion segun el dominio del correo.")
public record CreateUserRequest(
        @NotBlank
        @Size(max = 90)
        @Schema(description = "Nombres del usuario.", example = "Juan")
        String firstName,

        @NotBlank
        @Size(max = 90)
        @Schema(description = "Apellidos del usuario.", example = "Perez")
        String lastName,

        @NotBlank
        @Email
        @Size(max = 180)
        @Schema(description = "Correo principal del usuario. Si su dominio esta en AUTH_ALLOWED_EMAIL_DOMAINS, el usuario se crea como GOOGLE; caso contrario, se crea como LOCAL pendiente de activacion.", example = "juan.perez@tecsup.edu.pe")
        String institutionalEmail,

        @Email
        @Size(max = 180)
        @Schema(description = "Correo personal alternativo.", example = "juan.personal@gmail.com")
        String personalEmail,

        @Pattern(regexp = "^[0-9]{8}$")
        @Schema(description = "DNI peruano de 8 digitos.", example = "12345678")
        String dni,

        @Pattern(regexp = "^[0-9]{9}$")
        @Schema(description = "Celular peruano de 9 digitos.", example = "987654321")
        String phone,

        @Size(max = 500)
        @Schema(description = "URL de foto de perfil si existe.", example = "https://cdn.tecsup.edu.pe/users/juan.png")
        String photoUrl,

        @Size(max = 40)
        @Schema(description = "Codigo de sede.", example = "LIMA")
        String campusCode,

        @Size(max = 40)
        @Schema(description = "Codigo de carrera.", example = "SOFTWARE")
        String careerCode,

        @Size(max = 40)
        @Schema(description = "Codigo de area administrativa o academica.", example = "INNOVATION")
        String areaCode,

        @NotBlank
        @Pattern(regexp = "STUDENT|TEACHER|ADMIN|STAFF|COORDINATOR")
        @Schema(description = "Tipo de usuario.", allowableValues = {"STUDENT", "TEACHER", "ADMIN", "STAFF", "COORDINATOR"}, example = "STUDENT")
        String userType,

        @Pattern(regexp = "ACTIVE|INACTIVE|DISABLED|PENDING")
        @Schema(description = "Estado inicial solicitado para usuarios GOOGLE. Para usuarios LOCAL el backend fuerza PENDING hasta que creen su contrasena.", allowableValues = {"ACTIVE", "INACTIVE", "DISABLED", "PENDING"}, example = "ACTIVE")
        String status,

        @Pattern(regexp = "LOCAL|GOOGLE")
        @Schema(description = "Campo de compatibilidad. El backend lo ignora y deriva el proveedor por dominio: GOOGLE para dominios permitidos, LOCAL para dominios externos.", allowableValues = {"LOCAL", "GOOGLE"}, example = "GOOGLE")
        String provider
) {
}
