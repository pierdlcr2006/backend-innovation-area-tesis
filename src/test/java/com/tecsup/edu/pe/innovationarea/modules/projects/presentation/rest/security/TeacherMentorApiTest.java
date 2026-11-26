package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorDashboardUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CompleteProjectStageUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RespondMentorAssignmentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableView;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeacherMentorApiTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private GetMyMentorProjectsUseCase mentorProjects;
    @MockitoBean private GetMyMentorDashboardUseCase mentorDashboard;
    @MockitoBean private SearchProjectsUseCase searchProjects;
    @MockitoBean private ProjectRepositoryPort projectRepository;
    @MockitoBean private CompleteProjectStageUseCase completeStage;
    @MockitoBean private RespondMentorAssignmentUseCase mentorAssignments;
    @MockitoBean private ManageDeliverablesUseCase deliverables;

    @Test
    void teacherCanListAndAnswerOwnMentorInvitationButStudentCannot() throws Exception {
        UUID teacher = UUID.randomUUID(), projectId = UUID.randomUUID();
        var pending = MentorAssignment.pending(projectId, "Proyecto piloto", teacher, UUID.randomUUID(), Instant.now());
        when(mentorAssignments.listMine(teacher)).thenReturn(List.of(pending));
        when(mentorAssignments.respond(projectId, teacher, true)).thenReturn(pending.respond(teacher, true, Instant.now()));

        mockMvc.perform(get("/v1/mentors/me/assignments").with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].projectName").value("Proyecto piloto"))
                .andExpect(jsonPath("$.data[0].status").value("PENDING"));
        mockMvc.perform(post("/v1/projects/{id}/mentor/accept", projectId)
                        .with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));
        mockMvc.perform(get("/v1/mentors/me/assignments")
                        .with(authentication(auth(UUID.randomUUID(), "STUDENT"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherGetsOwnOverviewAndDashboardMetrics() throws Exception {
        UUID teacher = UUID.randomUUID();
        UUID project = UUID.randomUUID();
        when(mentorProjects.get(teacher)).thenReturn(List.of(new MentorProjectOverviewResult(project, "Proyecto",
                "INCUBATION", 50, 2, 1, 1, 1, LocalDate.now().plusDays(2), "Revisar alcance",
                Instant.now(), UUID.randomUUID(), "Equipo A", Instant.now())));
        when(mentorDashboard.get(teacher)).thenReturn(new MentorDashboardResult(1,
                List.of(new MentorDashboardResult.UpcomingDelivery(project, "Proyecto", LocalDate.now().plusDays(2), 1)),
                List.of(new MentorDashboardResult.OverdueAlert(project, "Proyecto", 1)), 2, 3,
                List.of(), new MentorDashboardWorkResult(null, null, null, null, List.of(
                        new MentorDashboardWorkResult.Milestone(UUID.randomUUID(), project, "Proyecto", "Piloto",
                                LocalDate.now().plusDays(2))))));

        mockMvc.perform(get("/v1/mentors/me/projects").with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].projectId").value(project.toString()))
                .andExpect(jsonPath("$.data[0].completedPercentage").value(50));
        mockMvc.perform(get("/v1/mentors/me/dashboard").with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeProjects").value(1))
                .andExpect(jsonPath("$.data.upcomingSessions").value(2))
                .andExpect(jsonPath("$.data.pendingEvaluations").value(3))
                .andExpect(jsonPath("$.data.work.upcomingMilestones[0].stageName").value("Piloto"));
        mockMvc.perform(get("/v1/mentors/me/dashboard").with(authentication(auth(UUID.randomUUID(), "STUDENT"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/v1/mentors/me/projects").with(authentication(auth(UUID.randomUUID(), "STUDENT"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void coverIsServedOnlyToAnActiveMentorOfTheProject() throws Exception {
        UUID teacher = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        var now = Instant.parse("2026-10-20T10:00:00Z");
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(teacher), ProjectMemberRole.MENTOR, new UserId(owner), now);
        var projectId = project.id().value();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        byte[] jpeg = { (byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9 };
        when(mentorDashboard.cover(projectId)).thenReturn(Optional.of(jpeg));
        String path = "/v1/mentors/me/dashboard/projects/{id}/cover";

        mockMvc.perform(get(path, projectId).with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(jpeg));
        mockMvc.perform(get(path, projectId).with(authentication(auth(UUID.randomUUID(), "TEACHER"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path, projectId).with(authentication(auth(teacher, "STUDENT"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(path, "id-invalido").with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isBadRequest());
        verify(mentorDashboard).cover(projectId);
        byte[] agenda = { (byte) 0xff, (byte) 0xd8, (byte) 0xff, 0 };
        when(mentorDashboard.emptyAgendaCover()).thenReturn(Optional.of(agenda));
        mockMvc.perform(get("/v1/mentors/me/dashboard/cover").with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(agenda));
        mockMvc.perform(get("/v1/mentors/me/dashboard/cover").with(authentication(auth(teacher, "STUDENT"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherCannotOverrideMentorFilterWhenSearchingProjects() throws Exception {
        UUID teacher = UUID.randomUUID();
        when(searchProjects.search(any())).thenReturn(new PagedResult<>(List.of(), 0, 20, 0, 0, true, true));

        mockMvc.perform(get("/v1/projects").param("mentorId", UUID.randomUUID().toString())
                        .with(authentication(auth(teacher, "TEACHER"))))
                .andExpect(status().isOk());

        var captor = ArgumentCaptor.forClass(SearchProjectsQuery.class);
        verify(searchProjects).search(captor.capture());
        assertThat(captor.getValue().mentorId()).isEqualTo(teacher);
    }

    @Test
    void activeMentorCanCompleteStageButAnotherTeacherCannot() throws Exception {
        UUID owner = UUID.randomUUID();
        UUID mentor = UUID.randomUUID();
        UUID outsider = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        when(projectRepository.findById(project.id().value())).thenReturn(Optional.of(project));
        when(completeStage.completeStage(any())).thenReturn(ProjectApplicationMapper.toResult(project));
        String path = "/v1/projects/" + project.id().value() + "/stages/" + UUID.randomUUID() + "/complete";

        mockMvc.perform(patch(path).with(authentication(mentorAuth(mentor))))
                .andExpect(status().isOk());
        mockMvc.perform(patch(path).with(authentication(mentorAuth(outsider))))
                .andExpect(status().isForbidden());
    }

    @Test
    void swaggerDocumentsMentorEndpointsInSpanish() throws Exception {
        mockMvc.perform(get("/v3/api-docs/innovation-projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/mentors/me/projects'].get.summary")
                        .value("Ver mis proyectos como mentor"))
                .andExpect(jsonPath("$.paths['/v1/mentors/me/dashboard'].get.summary")
                        .value("Ver mi dashboard de mentoría"))
                .andExpect(jsonPath("$.paths['/v1/rubrics/{rubricId}'].get.summary")
                        .value("Consultar rúbrica"))
                .andExpect(jsonPath("$.paths['/v1/projects/{projectId}/deliverables'].get.summary")
                        .value("Listar entregables del proyecto"));
    }

    @Test
    void oldTeacherTokenCannotCreateEvaluateOrAlterKpis() throws Exception {
        UUID project = UUID.randomUUID();
        var user = new AuthenticatedUser(UUID.randomUUID(), "docente@example.com", "old-session",
                Set.of("TEACHER"), Set.of("PROJECT_CREATE", "PROJECT_UPDATE", "PROJECT_EVALUATE"));
        var token = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        mockMvc.perform(post("/v1/projects").with(authentication(token)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Proyecto\",\"description\":\"Descripción\",\"innovationLineCode\":\"AGROTEC\",\"campusCode\":\"LIMA\",\"careerCode\":\"SOFTWARE\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/v1/projects/{projectId}/evaluations", project).with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"score\":80}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/v1/projects/{projectId}/kpis", project).with(authentication(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"KPI\",\"name\":\"Avance\",\"value\":\"80\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void onlyParticipantSubmitsAndOnlyActiveMentorEvaluatesDeliverable() throws Exception {
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID(), stage = UUID.randomUUID();
        UUID document = UUID.randomUUID(), rubric = UUID.randomUUID(), criterion = UUID.randomUUID();
        Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), Instant.now());
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), Instant.now());
        UUID projectId = project.id().value();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(deliverables.submit(projectId, stage, document, owner)).thenReturn(new DeliverableView(stage,
                projectId, "Hito", LocalDate.now(), rubric, ProjectDeliverable.Status.SUBMITTED, 1,
                document, "evidencia.pdf", "local://evidencia.pdf", owner, Instant.now(), null, null));
        when(deliverables.evaluate(any())).thenReturn(new DeliverableEvaluation(UUID.randomUUID(), stage,
                projectId, document, 1, mentor, rubric, java.math.BigDecimal.TEN, "Aprobado",
                ProjectDeliverable.Status.APPROVED,
                List.of(new ProjectRubric.Score(criterion, java.math.BigDecimal.TEN, null)), Instant.now()));

        String submission = "{\"documentId\":\"" + document + "\"}";
        String evaluation = "{\"rubricId\":\"" + rubric + "\",\"decision\":\"APPROVED\","
                + "\"generalComment\":\"Aprobado\",\"criteria\":[{\"criterionId\":\"" + criterion
                + "\",\"score\":10}]}";
        mockMvc.perform(post("/v1/projects/{projectId}/deliverables/{id}/submit", projectId, stage)
                        .with(authentication(auth(owner, "STUDENT"))).contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));
        mockMvc.perform(post("/v1/projects/{projectId}/deliverables/{id}/submit", projectId, stage)
                        .with(authentication(mentorAuth(mentor))).contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/v1/projects/{projectId}/deliverables/{id}/evaluations", projectId, stage)
                        .with(authentication(auth(owner, "STUDENT"))).contentType(MediaType.APPLICATION_JSON)
                        .content(evaluation))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/v1/projects/{projectId}/deliverables/{id}/evaluations", projectId, stage)
                        .with(authentication(mentorAuth(mentor))).contentType(MediaType.APPLICATION_JSON)
                        .content(evaluation))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalScore").value(10));
    }

    private UsernamePasswordAuthenticationToken auth(UUID id, String role) {
        var user = new AuthenticatedUser(id, "user@example.com", "session", Set.of(role), Set.of("PROJECT_READ"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    private UsernamePasswordAuthenticationToken mentorAuth(UUID id) {
        var user = new AuthenticatedUser(id, "mentor@example.com", "session", Set.of("TEACHER"),
                Set.of("PROJECT_READ", "PROJECT_STAGE_COMPLETE"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
