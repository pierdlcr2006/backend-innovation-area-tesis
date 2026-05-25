package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamsQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;

import java.util.Optional;
import java.util.UUID;

public interface TeamRepositoryPort {

    Optional<Team> findById(UUID id);

    Optional<Team> findByInvitationId(UUID invitationId);

    Team save(Team team);

    PagedResult<Team> search(SearchTeamsQuery query);
}
