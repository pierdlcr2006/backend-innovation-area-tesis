package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateMyProfileCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PublicUserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetPublicUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserProfileUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserProfileOpenApiTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetUserProfileUseCase getUserProfileUseCase;

    @MockitoBean
    private UpdateUserProfileUseCase updateUserProfileUseCase;

    @MockitoBean
    private GetPublicUserProfileUseCase getPublicUserProfileUseCase;

    @Test
    void documentsProfileOperationsAndSafeUpdateContractInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs/user-management"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/users/me/profile'].get.summary")
                        .value("Consultar mi perfil"))
                .andExpect(jsonPath("$.paths['/v1/users/me/profile'].put.summary")
                        .value("Editar mi perfil"))
                .andExpect(jsonPath("$.paths['/v1/users/me/profile'].put.responses['400'].description")
                        .value("Uno o más campos no cumplen las reglas de validación."))
                .andExpect(jsonPath("$.components.schemas.UpdateMyProfileRequest.properties.firstName").exists())
                .andExpect(jsonPath("$.components.schemas.UpdateMyProfileRequest.properties.personalEmail").exists())
                .andExpect(jsonPath("$.components.schemas.UpdateMyProfileRequest.properties.userType").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.UpdateMyProfileRequest.properties.status").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.UpdateMyProfileRequest.properties.roles").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.UserProfileResponse.properties.roles").exists())
                .andExpect(jsonPath("$.components.schemas.UserProfileResponse.properties.permissions").exists());
    }

    @Test
    void publicProfileOmitsPrivateDataAndRequiresAuthentication() throws Exception {
        UUID otherUserId = UUID.randomUUID();
        when(getPublicUserProfileUseCase.getProfile(otherUserId)).thenReturn(new PublicUserProfileResult(
                otherUserId, "Ana", "Torres", "Ana Torres", null, "LIMA", "SOFTWARE", null, "STUDENT"));

        mockMvc.perform(get("/v1/users/" + otherUserId + "/profile"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v1/users/" + otherUserId + "/profile")
                        .with(authentication(authenticationToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Ana Torres"))
                .andExpect(jsonPath("$.data.dni").doesNotExist())
                .andExpect(jsonPath("$.data.personalEmail").doesNotExist())
                .andExpect(jsonPath("$.data.phone").doesNotExist())
                .andExpect(jsonPath("$.data.roles").doesNotExist())
                .andExpect(jsonPath("$.data.permissions").doesNotExist());

        mockMvc.perform(get("/v3/api-docs/user-management"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/users/{userId}/profile'].get.summary")
                        .value("Ver perfil de otro participante"));
    }

    @Test
    void returnsOnlyAuthenticatedUsersProfile() throws Exception {
        when(getUserProfileUseCase.getProfile(USER_ID)).thenReturn(profile());

        mockMvc.perform(get("/v1/users/me/profile").with(authentication(authenticationToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(USER_ID.toString()))
                .andExpect(jsonPath("$.data.fullName").value("Piero De la Cruz"))
                .andExpect(jsonPath("$.data.roles[0].code").value("STUDENT"))
                .andExpect(jsonPath("$.data.permissions[0]").value("APPLICATION_READ_OWN"));

        verify(getUserProfileUseCase).getProfile(USER_ID);
    }

    @Test
    void requiresAuthenticationToReadProfile() throws Exception {
        mockMvc.perform(get("/v1/users/me/profile"))
                .andExpect(status().isUnauthorized());

        verify(getUserProfileUseCase, never()).getProfile(any());
    }

    @Test
    void mapsValidatedPersonalFieldsWithoutAcceptingInstitutionalChanges() throws Exception {
        when(updateUserProfileUseCase.updateProfile(any())).thenReturn(profile());

        mockMvc.perform(put("/v1/users/me/profile")
                        .with(authentication(authenticationToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Piero",
                                  "lastName": "De la Cruz",
                                  "personalEmail": "piero.personal@gmail.com",
                                  "phone": "987654321",
                                  "photoUrl": "https://cdn.tecsup.edu.pe/perfiles/piero.jpg",
                                  "userType": "ADMIN",
                                  "status": "ACTIVE",
                                  "roles": ["SUPER_ADMIN"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userType").value("STUDENT"));

        ArgumentCaptor<UpdateMyProfileCommand> command = ArgumentCaptor.forClass(UpdateMyProfileCommand.class);
        verify(updateUserProfileUseCase).updateProfile(command.capture());
        assertThat(command.getValue().userId()).isEqualTo(USER_ID);
        assertThat(command.getValue().firstName()).isEqualTo("Piero");
        assertThat(command.getValue().lastName()).isEqualTo("De la Cruz");
    }

    @Test
    void rejectsInvalidProfileBeforeCallingUseCase() throws Exception {
        mockMvc.perform(put("/v1/users/me/profile")
                        .with(authentication(authenticationToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Piero123",
                                  "lastName": "",
                                  "personalEmail": "correo-invalido",
                                  "phone": "123",
                                  "photoUrl": "ftp://example.com/foto.jpg"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verify(updateUserProfileUseCase, never()).updateProfile(any());
    }

    private UsernamePasswordAuthenticationToken authenticationToken() {
        var principal = new AuthenticatedUser(
                USER_ID,
                "piero@tecsup.edu.pe",
                "session-1",
                Set.of("STUDENT"),
                Set.of("APPLICATION_READ_OWN")
        );
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    private UserProfileResult profile() {
        return new UserProfileResult(
                USER_ID.toString(),
                "Piero",
                "De la Cruz",
                "Piero De la Cruz",
                "piero@tecsup.edu.pe",
                "piero.personal@gmail.com",
                "12345678",
                "987654321",
                "https://cdn.tecsup.edu.pe/perfiles/piero.jpg",
                "LIMA",
                "SOFTWARE",
                "INNOVATION",
                "STUDENT",
                "ACTIVE",
                "GOOGLE",
                Set.of(new RoleSummaryResult("STUDENT", "Estudiante", Set.of("APPLICATION_READ_OWN"))),
                Set.of("APPLICATION_READ_OWN"),
                Instant.parse("2026-01-15T14:30:00Z"),
                Instant.parse("2026-09-26T23:45:00Z"),
                Instant.parse("2026-09-26T22:10:00Z")
        );
    }
}
