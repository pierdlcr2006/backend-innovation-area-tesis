package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectCommentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorFeedbackNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.UUID;

@Service
public class AddMentorFeedbackService implements AddMentorFeedbackUseCase {

    private final ProjectRepositoryPort projects;
    private final UserLookupPort users;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final MentorFeedbackNotificationPort notification;
    private final ProjectFeedbackRecipientPort recipients;
    private final Clock clock;

    public AddMentorFeedbackService(ProjectRepositoryPort projects, UserLookupPort users, ProjectAuditPort audit,
                                    ProjectEventPublisherPort events, MentorFeedbackNotificationPort notification,
                                    ProjectFeedbackRecipientPort recipients,
                                    Clock clock) {
        this.projects = projects;
        this.users = users;
        this.audit = audit;
        this.events = events;
        this.notification = notification;
        this.recipients = recipients;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectCommentResult add(AddProjectCommentCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), users);
        var project = projects.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        project.addMentorFeedback(command.content(), new UserId(command.actorId()), clock.instant());
        var comment = project.comments().getLast();
        projects.save(project);
        audit.recordProjectUpdated(project.id().value(), command.actorId());
        events.publishProjectChanged(project.id().value(), "PROJECT_MENTOR_FEEDBACK_ADDED");
        var recipientIds = new LinkedHashSet<UUID>();
        project.members().stream()
                .filter(member -> member.active() && (member.role() == ProjectMemberRole.OWNER
                        || member.role() == ProjectMemberRole.MEMBER))
                .map(member -> member.userId().value()).forEach(recipientIds::add);
        recipientIds.addAll(recipients.activeLinkedTeamMemberIds(project.id().value()));
        recipientIds.remove(command.actorId());
        notification.notifyParticipants(project.id().value(), recipientIds, project.name());
        return new ProjectCommentResult(comment.id(), comment.authorId().value(), comment.content(),
                comment.kind().name(), comment.createdAt(), comment.editedAt());
    }
}
