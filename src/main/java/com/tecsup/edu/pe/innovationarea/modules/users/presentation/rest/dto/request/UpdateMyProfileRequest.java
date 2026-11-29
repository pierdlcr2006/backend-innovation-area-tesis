package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateMyProfileRequest(
        @Schema(description = "Nombres del participante.", example = "Piero", maxLength = 90)
        @NotBlank(message = "no debe estar vacío")
        @Size(max = 90, message = "debe tener como máximo 90 caracteres")
        @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M}' .-]*$", message = "solo puede contener letras, espacios, apóstrofes, puntos y guiones")
        String firstName,

        @Schema(description = "Apellidos del participante.", example = "De la Cruz", maxLength = 90)
        @NotBlank(message = "no debe estar vacío")
        @Size(max = 90, message = "debe tener como máximo 90 caracteres")
        @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M}' .-]*$", message = "solo puede contener letras, espacios, apóstrofes, puntos y guiones")
        String lastName,

        @Schema(description = "Correo personal opcional. Enviar null o una cadena vacía para eliminarlo.", example = "piero.personal@gmail.com", nullable = true, maxLength = 180)
        @Email(message = "debe tener un formato válido")
        @Size(max = 180, message = "debe tener como máximo 180 caracteres")
        String personalEmail,

        @Schema(description = "Celular peruano opcional de exactamente 9 dígitos. Enviar null o una cadena vacía para eliminarlo.", example = "987654321", nullable = true, pattern = "^[0-9]{9}$")
        @Pattern(regexp = "^$|^[0-9]{9}$", message = "debe contener exactamente 9 dígitos")
        String phone,

        @Schema(description = "URL pública opcional de la fotografía de perfil. Debe utilizar HTTP o HTTPS.", example = "https://cdn.tecsup.edu.pe/perfiles/piero.jpg", nullable = true, maxLength = 500)
        @Size(max = 500, message = "debe tener como máximo 500 caracteres")
        @Pattern(regexp = "^$|^https?://[^\\s]+$", message = "debe ser una URL HTTP o HTTPS válida")
        String photoUrl
) {
}
