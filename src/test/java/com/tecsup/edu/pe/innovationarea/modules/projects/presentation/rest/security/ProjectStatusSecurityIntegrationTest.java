package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ChangeProjectStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectStatusSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectRepositoryPort projects;

    @MockitoBean
    private ChangeProjectStatusUseCase changeStatus;

    @Test
    void onlyOwnerCanSubmitThroughHttp() throws Exception {
        UUID ownerId = UUID.randomUUID();
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(ownerId), Instant.now());
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(changeStatus.changeStatus(any())).thenReturn(ProjectApplicationMapper.toResult(project));
        String path = "/v1/projects/" + project.id().value() + "/status";

        mockMvc.perform(patch(path).with(authentication(auth(UUID.randomUUID())))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUBMITTED\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch(path).with(authentication(auth(ownerId)))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUBMITTED\"}"))
                .andExpect(status().isOk());
    }

    private UsernamePasswordAuthenticationToken auth(UUID id) {
        AuthenticatedUser user = new AuthenticatedUser(id, "user@example.com", "session", Set.of(),
                Set.of("PROJECT_SUBMIT", "PROJECT_UPDATE"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
