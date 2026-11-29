package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectAccessTest {

    private final UUID ownerId = UUID.randomUUID();
    private final Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción",
            null, new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
            new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(),
            new UserId(ownerId), Instant.parse("2026-10-17T10:00:00Z"));
    private final ProjectRepositoryPort repository = mock(ProjectRepositoryPort.class);
    private final ProjectFeedbackRecipientPort teamMembers = mock(ProjectFeedbackRecipientPort.class);
    private final ProjectAccess access = new ProjectAccess(repository, teamMembers);

    @Test
    void ownerCanEditAndSubmitButOtherStudentCannot() {
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        Authentication owner = auth(ownerId, "PROJECT_UPDATE", "PROJECT_SUBMIT");
        Authentication other = auth(UUID.randomUUID(), "PROJECT_UPDATE", "PROJECT_SUBMIT");

        assertThat(access.canEdit(project.id().value(), owner)).isTrue();
        assertThat(access.canChangeStatus(project.id().value(), "SUBMITTED", owner)).isTrue();
        assertThat(access.canEdit(project.id().value(), other)).isFalse();
        assertThat(access.canChangeStatus(project.id().value(), "SUBMITTED", other)).isFalse();
    }

    @Test
    void reviewAndApprovalRequireTheirSpecificPermission() {
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        Authentication student = auth(ownerId, "PROJECT_UPDATE", "PROJECT_SUBMIT");
        Authentication reviewer = auth(UUID.randomUUID(), "PROJECT_REVIEW");
        Authentication coordinator = auth(UUID.randomUUID(), "PROJECT_APPROVE");

        assertThat(access.canChangeStatus(project.id().value(), "APPROVED", student)).isFalse();
        assertThat(access.canChangeStatus(project.id().value(), "IN_REVIEW", reviewer)).isTrue();
        assertThat(access.canChangeStatus(project.id().value(), "APPROVED", coordinator)).isTrue();
        assertThat(access.canEdit(project.id().value(), coordinator)).isTrue();
        assertThat(access.canChangeStatus(project.id().value(), "INVALID", coordinator)).isFalse();
    }

    @Test
    void mentoringIsVisibleToMembersAndFeedbackOnlyToMentor() {
        UUID mentorId = UUID.randomUUID();
        project.addMember(new UserId(mentorId), ProjectMemberRole.MENTOR, new UserId(ownerId),
                java.time.Instant.parse("2026-10-17T10:00:00Z"));
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));

        assertThat(access.canViewMentoring(project.id().value(), auth(ownerId, "PROJECT_READ"))).isTrue();
        assertThat(access.canViewMentoring(project.id().value(), auth(mentorId, "PROJECT_READ"))).isTrue();
        assertThat(access.canViewMentoring(project.id().value(), auth(UUID.randomUUID(), "PROJECT_READ"))).isFalse();
        assertThat(access.isMentor(project.id().value(), auth(mentorId, "PROJECT_COMMENT_CREATE"))).isTrue();
        assertThat(access.isMentor(project.id().value(), auth(ownerId, "PROJECT_COMMENT_CREATE"))).isFalse();
    }

    @Test
    void linkedActiveTeamMemberCanViewMentoring() {
        UUID teammateId = UUID.randomUUID();
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        when(teamMembers.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of(teammateId));

        assertThat(access.canViewSession(project.id().value(), auth(teammateId, "PROJECT_READ"))).isTrue();
        assertThat(access.canViewSession(project.id().value(), auth(UUID.randomUUID(), "PROJECT_READ"))).isFalse();
    }

    @Test
    void teacherReadsAndCompletesStagesOnlyWhileActiveMentor() {
        UUID mentorId = UUID.randomUUID();
        UUID otherTeacherId = UUID.randomUUID();
        project.addMember(new UserId(mentorId), ProjectMemberRole.MENTOR, new UserId(ownerId),
                Instant.parse("2026-10-17T10:00:00Z"));
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        Authentication mentor = teacher(mentorId);
        Authentication outsider = teacher(otherTeacherId);

        assertThat(access.canViewProject(project.id().value(), mentor)).isTrue();
        assertThat(access.canCompleteStage(project.id().value(), mentor)).isTrue();
        assertThat(access.canViewProject(project.id().value(), outsider)).isFalse();
        assertThat(access.canViewMentoring(project.id().value(), outsider)).isFalse();
        assertThat(access.canCompleteStage(project.id().value(), outsider)).isFalse();

        project.removeMember(new UserId(mentorId), new UserId(ownerId),
                Instant.parse("2026-10-17T11:00:00Z"));
        assertThat(access.canViewProject(project.id().value(), mentor)).isFalse();
        assertThat(access.canCompleteStage(project.id().value(), mentor)).isFalse();
    }

    @Test
    void staleProjectUpdatePermissionDoesNotLetTeacherOwnerCompleteWithoutMentorship() {
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        var user = new AuthenticatedUser(ownerId, "teacher@example.com", "old-session", Set.of("TEACHER"),
                Set.of("PROJECT_UPDATE"));
        Authentication token = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        assertThat(access.canCompleteStage(project.id().value(), token)).isFalse();
    }

    @Test
    void messagesRequireActiveMentorOrTeamMembershipWithoutCoordinatorBypass() {
        UUID mentorId = UUID.randomUUID();
        UUID teammateId = UUID.randomUUID();
        UUID coordinatorId = UUID.randomUUID();
        project.addMember(new UserId(mentorId), ProjectMemberRole.MENTOR, new UserId(ownerId),
                Instant.parse("2026-10-17T10:00:00Z"));
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        when(teamMembers.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of(teammateId));

        assertThat(access.canUseMessages(project.id().value(), teacher(mentorId))).isTrue();
        assertThat(access.canUseMessages(project.id().value(), auth(teammateId, "PROJECT_READ"))).isTrue();
        assertThat(access.canUseMessages(project.id().value(), auth(coordinatorId, "PROJECT_APPROVE"))).isFalse();

        project.removeMember(new UserId(mentorId), new UserId(ownerId), Instant.parse("2026-10-17T11:00:00Z"));
        assertThat(access.canUseMessages(project.id().value(), teacher(mentorId))).isFalse();
    }

    private Authentication teacher(UUID id) {
        AuthenticatedUser user = new AuthenticatedUser(id, "teacher@example.com", "session", Set.of("TEACHER"),
                Set.of("PROJECT_READ", "PROJECT_STAGE_COMPLETE"));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    private Authentication auth(UUID id, String... permissions) {
        AuthenticatedUser user = new AuthenticatedUser(id, "user@example.com", "session", Set.of(), Set.of(permissions));
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
