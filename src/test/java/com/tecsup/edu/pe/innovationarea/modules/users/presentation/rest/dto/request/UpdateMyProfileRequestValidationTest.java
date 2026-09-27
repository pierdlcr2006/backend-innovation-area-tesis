package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateMyProfileRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidProfileAndEmptyOptionalFields() {
        var request = new UpdateMyProfileRequest("María José", "De la Cruz", "", "", "");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsInvalidNamesEmailPhoneAndPhotoUrl() {
        var request = new UpdateMyProfileRequest(
                "Piero123",
                "",
                "correo-invalido",
                "12345",
                "ftp://archivos.example.com/foto.jpg"
        );

        Set<String> invalidFields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertThat(invalidFields).containsExactlyInAnyOrder(
                "firstName", "lastName", "personalEmail", "phone", "photoUrl"
        );
    }
}
