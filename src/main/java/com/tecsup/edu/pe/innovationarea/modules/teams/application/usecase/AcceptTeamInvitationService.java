package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RespondTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.AcceptTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorshipPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamInvitationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class AcceptTeamInvitationService implements AcceptTeamInvitationUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamProjectMentorshipPort projectMentorship;
    private final Clock clock;

    public AcceptTeamInvitationService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher,
                                       TeamProjectMentorshipPort projectMentorship, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.projectMentorship = projectMentorship;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult accept(RespondTeamInvitationCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findByInvitationId(command.invitationId()).orElseThrow(() -> new TeamInvitationNotFoundException(command.invitationId()));
        var invitation = team.invitations().stream()
                .filter(candidate -> candidate.id().value().equals(command.invitationId()))
                .filter(candidate -> candidate.invitedUserId().value().equals(command.actorId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("TEAM_INVITATION_FORBIDDEN", "Only the invited user can accept this invitation"));
        java.util.UUID projectId = null;
        if (invitation.role() == TeamRole.MENTOR) {
            var linkedProjects = team.projects().stream().filter(project -> project.active()).toList();
            if (linkedProjects.size() != 1) {
                throw new BusinessException("TEAM_MENTOR_PROJECT_REQUIRED",
                        "La invitación de mentor requiere exactamente un proyecto activo vinculado al equipo");
            }
            projectId = linkedProjects.getFirst().projectId().value();
        }
        team.acceptInvitation(new InvitationId(command.invitationId()), new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        if (projectId != null) {
            projectMentorship.acceptMentor(projectId, command.actorId());
        }
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_INVITATION_ACCEPTED");
        var inviter = invitation.invitedBy().value();
        if (!inviter.equals(command.actorId())) {
            eventPublisher.invitationResponded(saved.id().value(), inviter, saved.name(), true);
        }
        return TeamApplicationMapper.toResult(saved);
    }
}
