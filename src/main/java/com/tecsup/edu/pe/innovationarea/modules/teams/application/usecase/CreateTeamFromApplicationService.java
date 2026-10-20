package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CreateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.InviteTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.ApplicationTeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamFromApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.GetTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.InviteTeamMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLinkPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLookupPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Set;
import java.util.UUID;

@Service
public class CreateTeamFromApplicationService implements CreateTeamFromApplicationUseCase {

    private static final Set<String> ELIGIBLE_STATUSES = Set.of(
            "SUBMITTED", "UNDER_REVIEW", "OBSERVED", "PRE_SELECTED", "ACCEPTED");

    private final TeamApplicationLookupPort applicationLookup;
    private final TeamApplicationLinkPort applicationLink;
    private final CreateTeamUseCase createTeam;
    private final InviteTeamMemberUseCase inviteMember;
    private final GetTeamUseCase getTeam;
    private final Clock clock;

    public CreateTeamFromApplicationService(TeamApplicationLookupPort applicationLookup,
                                            TeamApplicationLinkPort applicationLink,
                                            CreateTeamUseCase createTeam,
                                            InviteTeamMemberUseCase inviteMember,
                                            GetTeamUseCase getTeam,
                                            Clock clock) {
        this.applicationLookup = applicationLookup;
        this.applicationLink = applicationLink;
        this.createTeam = createTeam;
        this.inviteMember = inviteMember;
        this.getTeam = getTeam;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ApplicationTeamResult create(UUID applicationId, UUID actorId) {
        // Bloquear el expediente impide crear dos equipos si llegan peticiones concurrentes.
        var application = applicationLookup.findByIdForUpdate(applicationId).orElseThrow(() ->
                new ResourceNotFoundException("APPLICATION_NOT_FOUND", "La postulacion no existe"));
        if (!application.applicantUserId().equals(actorId)) {
            throw new AccessDeniedException("Solo el postulante puede crear su equipo");
        }
        if (!ELIGIBLE_STATUSES.contains(application.status())) {
            throw new BusinessException("APPLICATION_TEAM_INVALID_STATUS",
                    "El estado de la postulacion no permite crear un equipo");
        }
        var existingTeamId = applicationLink.findTeamId(applicationId);
        if (existingTeamId.isPresent()) {
            return new ApplicationTeamResult(applicationId, getTeam.getById(existingTeamId.get()));
        }
        var team = createTeam.create(new CreateTeamCommand(application.title(),
                "Equipo de la propuesta '" + application.title() + "'", application.campusCode(), Set.of(), actorId));
        for (UUID memberId : application.memberUserIds().stream().distinct().toList()) {
            if (!memberId.equals(actorId)) {
                team = inviteMember.invite(new InviteTeamMemberCommand(team.id(), memberId, "MEMBER",
                        "Te invitamos al equipo de la propuesta '" + application.title() + "'", 14, actorId));
            }
        }
        applicationLink.link(applicationId, team.id(), clock.instant());
        return new ApplicationTeamResult(applicationId, team);
    }
}
