package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamsQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.mapper.TeamPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.repository.SpringDataTeamRepository;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.specification.TeamJpaSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class TeamPersistenceAdapter implements TeamRepositoryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "campusCode", "status", "version", "createdAt", "updatedAt");

    private final SpringDataTeamRepository teamRepository;

    public TeamPersistenceAdapter(SpringDataTeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    public Optional<Team> findById(UUID id) {
        return teamRepository.findDetailedById(id)
                .filter(entity -> !entity.isDeleted())
                .map(TeamPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Team> findByInvitationId(UUID invitationId) {
        return teamRepository.findDetailedByInvitationId(invitationId)
                .filter(entity -> !entity.isDeleted())
                .map(TeamPersistenceMapper::toDomain);
    }

    @Override
    public Team save(Team team) {
        return TeamPersistenceMapper.toDomain(teamRepository.save(TeamPersistenceMapper.toEntity(team)));
    }

    @Override
    public PagedResult<Team> search(SearchTeamsQuery query) {
        var pageRequest = PageRequest.of(
                Math.max(query.page(), 0),
                Math.min(Math.max(query.size(), 1), 100),
                sort(query.sort())
        );
        var page = teamRepository.findAll(TeamJpaSpecification.from(query), pageRequest);
        return new PagedResult<>(
                page.getContent().stream().map(TeamPersistenceMapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    private Sort sort(String sortValue) {
        if (sortValue == null || sortValue.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "updatedAt");
        }
        String[] parts = sortValue.split(",");
        String field = parts[0].trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            field = "updatedAt";
        }
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }
}
